package movies;

import com.google.gson.Gson;
import common.RedisUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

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

        String get_movie_query = "select m.title, m.year, m.director, m.price, r.rating from movies m " +
                "left join ratings r on r.movieId = m.id " +
                "where m.id = ?";

        String get_genres_query = "select g.name from genres g " +
                "where g.id in (select gim.genreId from genres_in_movies gim where gim.movieId = ?);";

        String get_stars_query = "select s.id, s.name, s.birthYear, (select count(*) from stars_in_movies sim2 where sim2.starId = s.id) as movie_count from stars s " +
                "where s.id in (select sim.starId from stars_in_movies sim where sim.movieId = ?);";

        response.setContentType("application/json");

        String id = request.getParameter("id");
        System.out.println("/api/movie [Get]: id:" + id);

        PrintWriter out = response.getWriter();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement getMovie = conn.prepareStatement(get_movie_query);
             PreparedStatement getGenres = conn.prepareStatement(get_genres_query);
             PreparedStatement getStars = conn.prepareStatement(get_stars_query)
        ) {
            getMovie.setString(1, id);
            ResultSet rs = getMovie.executeQuery();


            JsonObject json = new JsonObject();
            rs.next();
            json.addProperty("title", rs.getString("title"));
            json.addProperty("year", rs.getString("year"));
            json.addProperty("director", rs.getString("director"));
            json.addProperty("price", rs.getDouble("price"));
            json.addProperty("rating", rs.getString("rating"));

            getGenres.setString(1, id);
            rs.close();

            rs = getGenres.executeQuery();

            JsonArray genres = new JsonArray();
            while (rs.next()) {
                genres.add(rs.getString("name"));
            }
            rs.close();
            json.add("genres", genres);

            getStars.setString(1, id);
            rs = getStars.executeQuery();

            JsonArray stars = new JsonArray();
            while (rs.next()) {
                JsonObject star = new JsonObject();
                star.addProperty("id", rs.getString("id"));
                star.addProperty("name", rs.getString("name"));
                star.addProperty("year", rs.getString("birthYear"));
                star.addProperty("movie_count", rs.getInt("movie_count"));
                stars.add(star);
            }
            json.add("stars", stars);

//            HttpSession session = request.getSession();
//            json.addProperty("query", (String) session.getAttribute("query"));
            Gson gson = new Gson();
            JsonObject session_info = gson.fromJson(RedisUtil.get("session:" + sessionId),  JsonObject.class);
            String saved_query = "";
            if(session_info.has("query")){
                saved_query = session_info.get("query").getAsString();
            }
            json.addProperty("query", saved_query);

            rs.close();

            out.write(json.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {
            System.err.println("/api/movie [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            response.setStatus(500);
        } finally {
            out.close();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String checkQuery = "select * from movies where title = ? and year = ? and  director = ?";
        String checkGenreQuery = "select * from genres where name = ?";
        String checkStarQuery = "select * from stars where name = ?";
        String addQuery = "call addMovie(?, ?, ?, ?, ?, ?)";

        response.setContentType("application/json");

        String input_title = request.getParameter("title");
        String input_year = request.getParameter("year");
        String input_director = request.getParameter("director");
        String input_price = request.getParameter("price");
        String input_star = request.getParameter("star");
        String input_genre = request.getParameter("genre");
        System.out.println("/api/movie [Post]: title:" + input_title + "; year:" + input_year + "; director:" + input_director + "; price:" + input_price + "; star:" + input_star + "; genre:" + input_genre);

        PrintWriter out = response.getWriter();

        try (Connection conn = writeDataSource.getConnection();
             PreparedStatement checkMovie = conn.prepareStatement(checkQuery);
             PreparedStatement checkGenre = conn.prepareStatement(checkGenreQuery);
             PreparedStatement checkStar = conn.prepareStatement(checkStarQuery);
             PreparedStatement addMovie = conn.prepareStatement(addQuery)
        ) {
            checkMovie.setString(1, input_title);
            checkMovie.setString(2, input_year);
            checkMovie.setString(3, input_director);
            try(ResultSet rs = checkMovie.executeQuery()){
                if (rs.next()) {throw new IOException("movie already exists");}
            }
            addMovie.setString(1, input_title);
            addMovie.setInt(2, Integer.parseInt(input_year));
            addMovie.setString(3, input_director);
            addMovie.setDouble(4, Double.parseDouble(input_price));
            addMovie.setString(5, input_star);
            addMovie.setString(6, input_genre);
            int rowsAffected = addMovie.executeUpdate();

            JsonObject json = new JsonObject();
            try(ResultSet rs = checkMovie.executeQuery()){
                if (rs.next()) {json.addProperty("movie_id", rs.getString("id"));}
            }
            checkGenre.setString(1, input_genre);
            try(ResultSet rs = checkGenre.executeQuery()){
                if (rs.next()) {json.addProperty("genre_id", rs.getString("id"));}
            }

            checkStar.setString(1, input_star);
            try(ResultSet rs = checkStar.executeQuery()){
                if (rs.next()) {json.addProperty("star_id", rs.getString("id"));}
            }

            json.addProperty("status", "success");
            json.addProperty("title", input_title);
            out.write(json.toString());
            response.setStatus(200);

        } catch (Exception e) {
            System.err.println("/api/movie [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
