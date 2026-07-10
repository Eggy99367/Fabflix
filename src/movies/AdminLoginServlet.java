package movies;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import common.Admin;
import common.RedisUtil;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import common.RecaptchaVerifyUtils;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

@WebServlet(name = "AdminLoginServlet", urlPatterns = "/api/admin_login")
public class AdminLoginServlet extends HttpServlet {
    private DataSource dataSource;
    private static final int SESSION_TTL_SECONDS = 24 * 60 * 60;
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
        RedisUtil.init();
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
//                    request.getSession().setAttribute("admin", new Admin(email));

                    String sessionId = UUID.randomUUID().toString();
                    JsonObject sessionObject = new JsonObject();
                    sessionObject.addProperty("admin", email);

                    RedisUtil.set("admin_session:" + sessionId, sessionObject.toString(), SESSION_TTL_SECONDS);

                    Cookie sessionCookie = new Cookie("redisAdminSessionId", sessionId);
                    sessionCookie.setHttpOnly(true);
                    sessionCookie.setPath("/");
                    sessionCookie.setMaxAge(SESSION_TTL_SECONDS);
                    response.addCookie(sessionCookie);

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