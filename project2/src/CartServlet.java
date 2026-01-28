import com.google.gson.JsonObject;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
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
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "CartServlet", urlPatterns = "/api/cart")
public class CartServlet extends HttpServlet {
    private final Gson gson = new Gson();
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String id = request.getParameter("id");
        String type = request.getParameter("type");
        double price = 0;
        if ("add".equals(type)) {
            price = Double.parseDouble(request.getParameter("price"));
        }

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
                    CartItem item = cart.get(id);
                    if (item == null) {
                        cart.put(id, new CartItem(1, price));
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

                case "fetch":{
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
            response.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {
            JsonObject json = new JsonObject();
            json.addProperty("errorMessage", e.getMessage());
            out.write(json.toString());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            out.close();
        }
    }
}
