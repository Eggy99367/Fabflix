import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
    private DataSource dataSource;
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String query = "select id from customers c where c.email = ? and c.password = ?";

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        try {
            StringBuilder sb = new StringBuilder();
            String line;
            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            JsonObject data = JsonParser.parseString(sb.toString()).getAsJsonObject();
            String email = data.get("email").getAsString();
            String password = data.get("password").getAsString();
            String gRecaptchaResponse = data.get("recaptcha").getAsString();

            boolean dev = false;
            if (data.has("dev") && !data.get("dev").isJsonNull()) {
                dev = data.get("dev").getAsBoolean();
            }
            System.out.println("/api/login [Post]: email:" + email + "; password:" + password + "; gRecaptchaResponse:" + gRecaptchaResponse);

            if (!dev) RecaptchaVerifyUtils.verify(gRecaptchaResponse);

            try (Connection conn = dataSource.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, email);
                statement.setString(2, password);

                int count = 0;
                int userId = 0;
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        count++;
                        userId = rs.getInt("id");
                    }
                }
                if (count == 1){
                    request.getSession().setAttribute("user", new User(userId));
                    response.setStatus(200);
                    System.out.println(userId + " logged in successfully");
                } else {
                    response.setStatus(401);
                }
            }
        } catch (Exception e) {
            System.err.println("/api/login [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}