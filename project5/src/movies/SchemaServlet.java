package movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "SchemaServlet", urlPatterns = "/api/schema")
public class SchemaServlet extends HttpServlet {
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String tableQuery = "show tables;";

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        System.out.println("/api/schema [Get]");
        PrintWriter out = response.getWriter();
        try {
            try (Connection conn = dataSource.getConnection();
                PreparedStatement getTables = conn.prepareStatement(tableQuery)) {
                JsonArray tables = new JsonArray();
                try (ResultSet rs = getTables.executeQuery()) {
                    while (rs.next()) {
                        tables.add(rs.getString("Tables_in_moviedb"));
                    }
                }
                JsonObject obj = new JsonObject();
                for (int i = 0; i < tables.size(); i++) {
                    String schemaQuery = "DESC `" + tables.get(i).getAsString() + "`";
                    try (PreparedStatement getSchema = conn.prepareStatement(schemaQuery);
                            ResultSet rs = getSchema.executeQuery()) {
                        JsonArray schema = new JsonArray();
                        while (rs.next()) {
                            JsonObject field = new JsonObject();
                            field.addProperty("field", rs.getString("Field"));
                            field.addProperty("type", rs.getString("Type"));
                            field.addProperty("null", rs.getString("Null"));
                            field.addProperty("key", rs.getString("Key"));
                            field.addProperty("default", rs.getString("Default"));
                            schema.add(field);
                        }
                        obj.add(tables.get(i).getAsString(), schema);
                    }
                }

                out.write(obj.toString());
                response.setStatus(200);
            }
        } catch (Exception e) {
            System.err.println("/api/schema [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}