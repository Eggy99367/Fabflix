package movies;

import common.RedisUtil;
import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "LogoutServlet", urlPatterns = "/api/logout")
public class LogoutServlet extends HttpServlet {
    public void init() {
        RedisUtil.init();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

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

        // Set header to JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        System.out.println("/api/logout [Post]");
        PrintWriter out = response.getWriter();
        try {
            System.out.println("User logged out successfully");
//            request.getSession().invalidate();
            RedisUtil.delete("session:" + sessionId);
            response.setStatus(200);
        } catch (Exception e) {
            System.err.println("/api/logout [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}