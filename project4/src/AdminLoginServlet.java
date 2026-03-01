import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jasypt.util.password.StrongPasswordEncryptor;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "AdminLoginServlet", urlPatterns = "/api/admin_login")
public class AdminLoginServlet extends HttpServlet {
    private DataSource dataSource;
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String query = "select * from employees e where e.email = ?";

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
            System.out.println("/api/admin_login [Post]: email:" + email + "; password:" + password + "; gRecaptchaResponse:" + gRecaptchaResponse);

            if (!dev) RecaptchaVerifyUtils.verify(gRecaptchaResponse);

            try (Connection conn = dataSource.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, email);

                int userId = 0;
                boolean success = false;
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        success = password.equals(rs.getString("password"));
                    }
                }
                if (success){
                    request.getSession().setAttribute("admin", new Admin(email));
                    response.setStatus(200);
                    System.out.println(userId + " admin logged in successfully");
                } else {
                    response.setStatus(401);
                }
            }
        } catch (Exception e) {
            System.err.println("/api/admin_login [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}