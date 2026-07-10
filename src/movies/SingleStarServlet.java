package movies;

import com.google.gson.JsonParser;
import common.RedisUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "SingleStarServlet", urlPatterns = "/api/star")
public class SingleStarServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    // Create a dataSource which registered in web.xml
    private DataSource writeDataSource;
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            writeDataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_master");
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
        RedisUtil.init();
    }

    private boolean contains(JsonArray array, String value) {
        if (value == null) return false;
        for (int i = 0; i < array.size(); i++) {
            if (array.get(i).getAsString().equals(value)) {
                return true;
            }
        }
        return false;
    }

    boolean containsStar(JsonArray array, String starId) {
        if (starId == null) return false;
        for (int i = 0; i < array.size(); i++) {
            if (array.get(i).getAsJsonObject().get("id").getAsString().equals(starId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        Cookie[] cookies = request.getCookies();
        String sessionId = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("redisSessionId".equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                    break;
                }
            }
        }

        String starQuery = "SELECT * from stars as s where s.id = ?";

        String moviesQuery = "SELECT\n" +
                "    m.id, m.title, m.year, m.director, m.price, r.rating,\n" +
                "    g.name AS genre,\n" +
                "    s.id AS star_id, s.name AS star,\n" +
                "    (SELECT COUNT(*) FROM stars_in_movies sim2 WHERE sim2.starId = s.id) AS movie_count\n" +
                "from (select movieId as id from stars_in_movies sim2 where sim2.starId = ?) sim\n" +
                "left join movies m on m.id = sim.id\n" +
                "left join ratings r on m.id = r.movieId\n" +
                "LEFT JOIN genres_in_movies gim ON m.id = gim.movieId\n" +
                "LEFT JOIN genres g ON gim.genreId = g.id\n" +
                "LEFT JOIN stars_in_movies sim ON m.id = sim.movieId\n" +
                "LEFT JOIN stars s ON sim.starId = s.id;";

        response.setContentType("application/json"); // Response mime type

        String id = request.getParameter("id");

        System.out.println("/api/star [Get]: id:" + id);

        PrintWriter out = response.getWriter();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement getStar = conn.prepareStatement(starQuery);
             PreparedStatement getRelatedMovies = conn.prepareStatement(moviesQuery)) {
            getStar.setString(1, id);

            ResultSet rs = getStar.executeQuery();

            JsonObject star = new JsonObject();

            while (rs.next()) {

                String s_id = rs.getString("id");
                String name = rs.getString("name");
                String year_of_birth = rs.getString("birthYear");
                star.addProperty("id", s_id);
                star.addProperty("name", name);
                star.addProperty("year_of_birth", year_of_birth);
            }

            rs.close();
            getRelatedMovies.setString(1, id);

            rs = getRelatedMovies.executeQuery();
            Map<String, JsonObject> movieMap = new LinkedHashMap<>();


            while (rs.next()) {
                String m_id = rs.getString("id");
                if (!movieMap.containsKey(m_id)){
                    JsonObject movie = new JsonObject();

                    movie.addProperty("id", m_id);
                    movie.addProperty("title", rs.getString("title"));
                    movie.addProperty("year", rs.getInt("year"));
                    movie.addProperty("director", rs.getString("director"));
                    movie.addProperty("price", rs.getDouble("price"));
                    movie.addProperty("rating", rs.getString("rating"));
                    movie.add("genres", new JsonArray());
                    movie.add("stars", new JsonArray());

                    movieMap.put(m_id, movie);
                }

                JsonObject currentMovie = movieMap.get(m_id);

                String genreName = rs.getString("genre");
                JsonArray genresArray = currentMovie.getAsJsonArray("genres");
                if (genreName != null && !contains(genresArray, genreName)) {
                    genresArray.add(genreName);
                }

                String starId = rs.getString("star_id");
                String starName = rs.getString("star");
                String movieCount = rs.getString("movie_count");

                JsonArray starsArray = currentMovie.getAsJsonArray("stars");
                if (starId != null && !containsStar(starsArray, starId)) {
                    JsonObject starObj = new JsonObject();
                    starObj.addProperty("id", starId);
                    starObj.addProperty("name", starName);
                    starObj.addProperty("movie_count", movieCount);
                    starsArray.add(starObj);
                }
            }

            JsonArray movies = new JsonArray();
            for (JsonObject m : movieMap.values()) {
                movies.add(m);
            }

            star.add("movies", movies);

//            HttpSession session = request.getSession();
//            star.addProperty("query", (String) session.getAttribute("query"));

            Gson gson = new Gson();
            JsonObject session_info = gson.fromJson(RedisUtil.get("session:" + sessionId),  JsonObject.class);
            String saved_query = "";
            if(session_info.has("query")){
                saved_query = session_info.get("query").getAsString();
            }
            star.addProperty("query", saved_query);


            rs.close();
            out.write(star.toString());
            response.setStatus(200);

        } catch (Exception e) {
            System.err.println("/api/star [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Log error to localhost log
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String insertQuery = "insert into stars (id, name, birthYear)\n" +
                "select @new_id := concat('nm', lpad(cast(substring(max(id), 3) as unsigned) + 1, 7, '0')), ?, ? FROM stars";
        String selectIdQuery = "SELECT @new_id";

        response.setContentType("application/json"); // Response mime type

        String name = request.getParameter("name");
        String birthYear = request.getParameter("birthYear");

        System.out.println("/api/star [Post]: name:" + name + " birthYear:" + birthYear);

        PrintWriter out = response.getWriter();

        try (Connection conn = writeDataSource.getConnection();
             PreparedStatement addStar = conn.prepareStatement(insertQuery)) {
            addStar.setString(1, name);
            if (birthYear == null || birthYear.isEmpty()) {
                addStar.setNull(2, java.sql.Types.INTEGER);
            } else {
                addStar.setInt(2, Integer.parseInt(birthYear));
            }

            int rowsAffected = addStar.executeUpdate();

            String newStarId = "";
            try (PreparedStatement getNewId = conn.prepareStatement(selectIdQuery);
                 ResultSet rs = getNewId.executeQuery()) {
                if (rs.next()) {
                    newStarId = rs.getString(1);
                }
            }

            JsonObject json = new JsonObject();
            json.addProperty("status", "success");
            json.addProperty("id", newStarId);
            json.addProperty("name", name);
            out.write(json.toString());
            response.setStatus(200);

        } catch (Exception e) {
            System.err.println("/api/star [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            request.getServletContext().log("Error:", e);
            response.setStatus(500);
        } finally {
            out.close();
        }
    }

}
