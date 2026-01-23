import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

@WebServlet(name = "ConnectionCheckServlet", urlPatterns = "/api/check")
public class ConnectionCheckServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Set header to JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        try {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("status", "success");
            jsonResponse.addProperty("message", "Hello from Tomcat Servlet!");
            jsonResponse.addProperty("serverTime", LocalDateTime.now().toString());
            jsonResponse.addProperty("contextPath", request.getContextPath());

            out.write(jsonResponse.toString());
            response.setStatus(200);
        } catch (Exception e) {
            response.setStatus(500);
            out.write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        } finally {
            out.close();
        }
    }
}