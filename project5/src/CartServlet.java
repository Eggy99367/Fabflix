import com.google.gson.JsonObject;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@WebServlet(name = "CartServlet", urlPatterns = "/api/cart")
public class CartServlet extends HttpServlet {

    private final Gson gson = new Gson();

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String movieQuery = "SELECT * from movies where id = ?";

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String id = request.getParameter("id");
        String type = request.getParameter("type");

        System.out.println("/api/cart [Post]: type:" + type + "; id:" + id);

        PrintWriter out = response.getWriter();
        try {
            HttpSession session = request.getSession();
            Map<String, CartItem> cart =
                    (Map<String, CartItem>) session.getAttribute("cart");

            if (cart == null) {
                cart = new HashMap<>();
            }

            switch (type) {
                case "add": {
                    if (id == null) {break;}
                    CartItem item = cart.get(id);
                    if (item == null) {
                        try (Connection conn = dataSource.getConnection();
                             PreparedStatement getMovie = conn.prepareStatement(movieQuery)) {

                            getMovie.setString(1, id);

                            ResultSet rs = getMovie.executeQuery();

                            rs.next();

                            cart.put(id, new CartItem(rs.getString("title"), 1, rs.getDouble("price")));

                            rs.close();
                        }

                    } else {
                        item.setQty(item.getQty() + 1);
                    }
                    break;
                }

                case "subtract": {
                    CartItem item = cart.get(id);
                    if (item != null) {
                        int nextQty = item.getQty() - 1;
                        if (nextQty <= 0) {
                            cart.remove(id);
                        } else {
                            item.setQty(nextQty);
                        }
                    }
                    break;
                }

                case "remove": {
                    cart.remove(id);
                    break;
                }

                case "empty": {
                    cart = new HashMap<>();
                    break;
                }

                case "fetch": {
                    break;
                }

                default:
                    throw new IllegalArgumentException("Unknown cart type: " + type);
            }

            session.setAttribute("cart", cart);

            JsonObject json = new JsonObject();
            json.add("cart", gson.toJsonTree(cart));
            json.addProperty("status", "success");
            json.addProperty("cartSize", cart.size());

            out.write(json.toString());
            response.setStatus(200);

        } catch (Exception e) {
            System.err.println("/api/cart [Post]: " + e.getMessage());
            JsonObject json = new JsonObject();
            json.addProperty("errorMessage", e.getMessage());
            out.write(json.toString());
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
