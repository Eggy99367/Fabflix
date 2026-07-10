package movies;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import common.RedisUtil;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;



// Declaring a WebServlet called StarsServlet, which maps to url "/api/stars"
@WebServlet(name = "MoviesServlet", urlPatterns = "/api/movies")
public class MoviesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int SESSION_TTL_SECONDS = 24 * 60 * 60;

    // Create a dataSource which registered in web.
    private DataSource dataSource;
    private String logPath;

    private boolean contains(JsonArray array, String value) {
        if (value == null) return false;
        for (int i = 0; i < array.size(); i++) {
            if (array.get(i).getAsString().equals(value)) {
                return true;
            }
        }
        return false;
    }

    private synchronized void writeLog(long ts, long tj) {
        try (java.io.FileWriter fw = new java.io.FileWriter(logPath, true);
             java.io.BufferedWriter bw = new java.io.BufferedWriter(fw);
             java.io.PrintWriter logOut = new java.io.PrintWriter(bw)) {
            logOut.println(ts + " " + tj);
        } catch (IOException e) {
            System.err.println("Error writing to performance log: " + e.getMessage());
        }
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
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
            logPath = config.getServletContext().getRealPath("/") + "performance_log.txt";
            System.out.println("Log file path: " + logPath);
        } catch (NamingException e) {
            e.printStackTrace();
        }
        RedisUtil.init();
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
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

        long startTimeTS = System.nanoTime();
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

        StringBuilder where_condition = new StringBuilder("where 1 = 1\n");
        List<Object> params = new ArrayList<>();

        if (title != null) {
            where_condition.append("and match (m.title) AGAINST (? in boolean mode)\n");
            String[] tokens = title.trim().split("\\s+");

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tokens.length; i++) {
                sb.append("+").append(tokens[i]).append("*");
                if (i < tokens.length - 1) {
                    sb.append(" ");
                }
            }
            params.add(sb.toString());
        }
        if (startWith != null) {
            if ("*".equals(startWith)){
                where_condition.append("and m.title not regexp '^[a-z|A-Z|0-9]'\n");
            } else {
                where_condition.append("and m.title like ?\n");
                params.add(startWith + "%");
            }
        }
        if (year != null) {
            where_condition.append("and m.year = ?\n");
            params.add(year);
        }
        if (director != null) {
            where_condition.append("and m.director like ?\n");
            params.add("%" + director + "%");
        }
        if (star != null){
            where_condition.append("and exists ( select 1 from stars_in_movies sim\n");
            where_condition.append("inner join stars s on s.id = sim.starId\n");
            where_condition.append("where sim.movieId = m.id and s.name like ?)\n");
            params.add("%" + star + "%");
        }
        if (genre != null){
            where_condition.append("and exists ( select 1 from genres_in_movies gim\n");
            where_condition.append("inner join genres g on g.id = gim.genreId\n");
            where_condition.append("where gim.movieId = m.id and g.name = ?)\n");
            params.add(genre);
        }

        String movieQuery = "select\n" +
                "    m.id, m.title, m.year, m.director, m.price, r.rating,\n" +
                "    g.name as genre,\n" +
                "    s.id as star_id, s.name as star,\n" +
                "    (select count(*) from stars_in_movies sim2 where sim2.starId = s.id) as movie_count\n" +
                "from (\n" +
                "         select m.id, m.title, m.year, m.director, m.price\n" +
                "         from movies m\n" +
                "         left join ratings r on m.id = r.movieId\n" +
                where_condition.toString() +
                orderQuery +
                "         limit ? offset ?\n" +
                "      ) as m\n" +
                "    left join ratings r on m.id = r.movieId\n" +
                "    left join genres_in_movies gim on m.id = gim.movieId\n" +
                "    left join genres g on gim.genreId = g.id\n" +
                "    left join stars_in_movies sim on m.id = sim.movieId\n" +
                "    left join stars s on sim.starId = s.id;";
        params.add(rpp);
        params.add(offset);

        String resultCntQuery = "select count(*) as result_count from movies m " + where_condition.toString();




        long startTimeTJ = System.nanoTime();
        long elapsedTimeTJ = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement getMovies = conn.prepareStatement(movieQuery);
             PreparedStatement getResultCnt = conn.prepareStatement(resultCntQuery))
        {
            for (int i = 0; i < params.size(); i++) {
                getMovies.setObject(i + 1, params.get(i));
            }
            for (int i = 0; i < params.size() - 2; i++) {
                getResultCnt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = getMovies.executeQuery();
            Map<String, JsonObject> movieMap = new LinkedHashMap<>();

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
            rs.close();
            


            rs = getResultCnt.executeQuery();
            rs.next();
            String resultCount = rs.getString("result_count");

            rs.close();
            long endTimeTJ = System.nanoTime();
            elapsedTimeTJ = endTimeTJ - startTimeTJ;

            JsonArray movies = new JsonArray();
            for (JsonObject m : movieMap.values()) {
                movies.add(m);
            }
            JsonObject finalResult = new JsonObject();
            finalResult.add("movies", movies);
            finalResult.addProperty("result_count", resultCount);
            out.write(finalResult.toString());

//            HttpSession session = request.getSession();
//            session.setAttribute("query", request.getQueryString());
            Gson gson = new Gson();
            JsonObject session_info = gson.fromJson(RedisUtil.get("session:" + sessionId),  JsonObject.class);
            session_info.addProperty("query", request.getQueryString());
            RedisUtil.set("session:" + sessionId, session_info.toString(), SESSION_TTL_SECONDS);

            response.setStatus(200);

        } catch (Exception e) {

            System.err.println("/api/movies [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            long endTimeTS = System.nanoTime();
            long elapsedTimeTS = endTimeTS - startTimeTS;
            writeLog(elapsedTimeTS, elapsedTimeTJ);
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}
