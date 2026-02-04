import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import com.google.gson.JsonParser;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;



// Declaring a WebServlet called StarsServlet, which maps to url "/api/stars"
@WebServlet(name = "MoviesServlet", urlPatterns = "/api/movies")
public class MoviesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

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

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();


        String title = request.getParameter("title");
        String startWith = request.getParameter("startWith");
        String year = request.getParameter("year");
        String director = request.getParameter("director");
        String star = request.getParameter("star");
        String genre = request.getParameter("genre");
        String rppStr = request.getParameter("rpp");
        String pageStr = request.getParameter("page");
        String order = request.getParameter("order");

        System.out.println("/api/movies [Get]: " +
            "title:" + title +
            "; startWith:" + startWith +
            "; year:" + year +
            "; director:" + director +
            "; star:" + star +
            "; genre:" + genre +
            "; rppStr:" + rppStr +
            "; pageStr:" + pageStr +
            "; order:" + order
        );

        int rpp;
        int page;
        String orderQuery;

        if (rppStr == null || rppStr.isEmpty()) {
            rpp = 25;
        } else {
            try {
                rpp = Integer.parseInt(rppStr);
            } catch (NumberFormatException e) {
                rpp = 25;
            }
        }
        if (pageStr == null || pageStr.isEmpty()) {
            page = 1;
        } else {
            try {
                page = Integer.parseInt(pageStr);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }
        if (order == null || order.isEmpty() || "0".equals(order)) {
            orderQuery = "order by r.rating desc, m.title asc\n";
        } else if ("1".equals(order)) {
            orderQuery = "order by r.rating desc, m.title desc\n";
        } else if ("2".equals(order)) {
            orderQuery = "order by r.rating asc, m.title asc\n";
        } else if ("3".equals(order)) {
            orderQuery = "order by r.rating asc, m.title desc\n";
        } else if ("4".equals(order)) {
            orderQuery = "order by m.title desc, r.rating asc\n";
        } else if ("5".equals(order)) {
            orderQuery = "order by m.title desc, r.rating desc\n";
        } else if ("6".equals(order)) {
            orderQuery = "order by m.title asc, r.rating asc\n";
        } else if ("7".equals(order)) {
            orderQuery = "order by m.title asc, r.rating desc\n";
        } else {
            orderQuery = "order by r.rating desc, m.title asc\n";
        }

        int offset = (page - 1) * rpp;

        try (Connection conn = dataSource.getConnection()) {

            Statement statement = conn.createStatement();

            String where_condition = "where 1 = 1\n";

            if (title != null) where_condition = where_condition + "and m.title like '%" + title + "%'\n";
            if (startWith != null) {
                if ("*".equals(startWith)){
                    where_condition = where_condition + "and m.title not regexp '^[a-z|A-Z|0-9]'\n";
                } else {
                    where_condition = where_condition + "and m.title like '" + startWith + "%'\n";
                }
            }
            if (year != null) where_condition = where_condition + "and m.year = " + year + "\n";
            if (director != null) where_condition = where_condition + "and m.director like '%" + director + "%'\n";
            if (star != null){
                String star_query = "and exists(\n" +
                        "    select 1 from stars_in_movies sim\n" +
                        "    inner join stars s on s.id = sim.starId\n" +
                        "    where sim.movieId = m.id and s.name like '%" + star + "%'\n" +
                        ")";
                where_condition = where_condition + star_query;
            }
            if (genre != null){
                String genre_query = "and exists(\n" +
                        "    select 1 from genres_in_movies gim\n" +
                        "    inner join genres g on g.id = gim.genreId\n" +
                        "    where gim.movieId = m.id and g.name = '" + genre + "'\n" +
                        ")";
                where_condition = where_condition + genre_query;
            }

            String query = "select\n" +
                    "    m.id, m.title, m.year, m.director, m.price, r.rating,\n" +
                    "    g.name as genre,\n" +
                    "    s.id as star_id, s.name as star,\n" +
                    "    (select count(*) from stars_in_movies sim2 where sim2.starId = s.id) as movie_count\n" +
                    "from (\n" +
                    "         select m.id, m.title, m.year, m.director, m.price\n" +
                    "         from movies m\n" +
                    "         left join ratings r on m.id = r.movieId\n" +
                                where_condition +
                                orderQuery +
                    "         limit " + String.valueOf(rpp) + " offset " + String.valueOf(offset) + "\n" +
                    "      ) as m\n" +
                    "    left join ratings r on m.id = r.movieId\n" +
                    "    left join genres_in_movies gim on m.id = gim.movieId\n" +
                    "    left join genres g on gim.genreId = g.id\n" +
                    "    left join stars_in_movies sim on m.id = sim.movieId\n" +
                    "    left join stars s on sim.starId = s.id;";
            // Perform the query
            ResultSet rs = statement.executeQuery(query);
            Map<String, JsonObject> movieMap = new LinkedHashMap<>();

            // Iterate through each row of rs
            while (rs.next()) {
                String id = rs.getString("id");
                if (!movieMap.containsKey(id)){
                    JsonObject movie = new JsonObject();

                    movie.addProperty("id", id);
                    movie.addProperty("title", rs.getString("title"));
                    movie.addProperty("year", rs.getString("year"));
                    movie.addProperty("director", rs.getString("director"));
                    movie.addProperty("price", rs.getDouble("price"));
                    movie.addProperty("rating", rs.getString("rating"));
                    movie.add("genres", new JsonArray());
                    movie.add("stars", new JsonArray());

                    movieMap.put(id, movie);
                }

                JsonObject currentMovie = movieMap.get(id);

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


            String resultCntQuery = "select count(*) as result_count from movies m " + where_condition;
            rs = statement.executeQuery(resultCntQuery);
            rs.next();
            String resultCount = rs.getString("result_count");

            rs.close();
            statement.close();

            JsonArray movies = new JsonArray();
            for (JsonObject m : movieMap.values()) {
                movies.add(m);
            }
            JsonObject finalResult = new JsonObject();
            finalResult.add("movies", movies);
            finalResult.addProperty("result_count", resultCount);
            out.write(finalResult.toString());

            HttpSession session = request.getSession();
            session.setAttribute("query", request.getQueryString());

            response.setStatus(200);

        } catch (Exception e) {

            System.err.println("/api/movies [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}
