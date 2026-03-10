import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


// Declaring a WebServlet called StarsServlet, which maps to url "/api/stars"
@WebServlet(name = "AutoCompleteServlet", urlPatterns = "/api/auto_complete")
public class AutoCompleteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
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

        System.out.println("/api/auto_complete [Get]: title:" + title);

        String autoCompleteQuery = "Select id, title from movies where match (title) against (? in boolean mode) limit 10";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement getAutoComplete = conn.prepareStatement(autoCompleteQuery);)
        {
            String[] tokens = title.trim().split("\\s+");

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tokens.length; i++) {
                sb.append("+").append(tokens[i]).append("*");
                if (i < tokens.length - 1) {
                    sb.append(" ");
                }
            }
            getAutoComplete.setString(1, sb.toString());
            JsonObject result = new JsonObject();
            JsonArray suggestions = new JsonArray();
            try (ResultSet rs = getAutoComplete.executeQuery()) {

                while (rs.next()) {
                    JsonObject movie = new JsonObject();
                    movie.addProperty("value", rs.getString("title"));
                    movie.addProperty("id", rs.getString("id"));

                    suggestions.add(movie);
                }
            }
            result.add("suggestions", suggestions);

            out.write(result.toString());

            HttpSession session = request.getSession();

            response.setStatus(200);

        } catch (Exception e) {

            System.err.println("/api/auto_complete [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
