import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

// Declaring a WebServlet called SingleStarServlet, which maps to url "/api/single-star"
@WebServlet(name = "SingleStarServlet", urlPatterns = "/api/star")
public class SingleStarServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    // Create a dataSource which registered in web.xml
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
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

        response.setContentType("application/json"); // Response mime type

        // Retrieve parameter id from url request.
        String id = request.getParameter("id");

        // The log message can be found in localhost log
        request.getServletContext().log("getting id: " + id);

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
            // Get a connection from dataSource

            // Construct a query with parameter represented by "?"
            String query = "SELECT * from stars as s where s.id = ?";

            // Declare our statement
            PreparedStatement statement = conn.prepareStatement(query);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            statement.setString(1, id);

            // Perform the query
            ResultSet rs = statement.executeQuery();

            JsonObject star = new JsonObject();

            // Iterate through each row of rs
            while (rs.next()) {

                String s_id = rs.getString("id");
                String name = rs.getString("name");
                String year_of_birth = rs.getString("birthYear");
                star.addProperty("id", s_id);
                star.addProperty("name", name);
                star.addProperty("year_of_birth", year_of_birth);
            }
            System.out.println("star");

            String movies_query = "SELECT\n" +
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

            statement = conn.prepareStatement(movies_query);
            statement.setString(1, id);

            rs = statement.executeQuery();
            Map<String, JsonObject> movieMap = new LinkedHashMap<>();
            System.out.println("star2");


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

            HttpSession session = request.getSession();
            star.addProperty("query", (String) session.getAttribute("query"));

            rs.close();
            statement.close();

            // Write JSON string to output
            out.write(star.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {
            // Write error message JSON object to output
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

}
