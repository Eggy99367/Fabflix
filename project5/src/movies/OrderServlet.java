package movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;

import com.google.gson.reflect.TypeToken;
import common.User;
import common.CartItem;
import common.RedisUtil;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;



// Declaring a WebServlet called StarsServlet, which maps to url "/api/stars"
@WebServlet(name = "OrderServlet", urlPatterns = "/api/order")
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final Gson gson = new Gson();
    // Create a dataSource which registered in web.
    private DataSource writeDataSource;
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            writeDataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_master");
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb_slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
        RedisUtil.init();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String query = "select s.orderId, s.saleDate, s.movieId, s.quantity, m.price, m.title\n" +
                "        from (select * from sales where orderId = ?) s\n" +
                "        left join movies m on m.id = s.movieId;";

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String order_id = request.getParameter("id");

        System.out.println("/api/order [Get]: id:" + order_id);

        try (Connection conn = dataSource.getConnection();
            PreparedStatement statement = conn.prepareStatement(query);
        ) {


            System.out.println("Connection Established");
            statement.setString(1, order_id);
            ResultSet rs = statement.executeQuery();
            System.out.println("Statement Executed");


            double total_price = 0;
            int total_amount = 0;
            JsonObject result = new JsonObject();
            JsonArray items = new JsonArray();

            while (rs.next()) {
                System.out.println("Rs Next");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");

                JsonObject item = new JsonObject();
                item.addProperty("movie_id", rs.getString("movieId"));
                item.addProperty("title", rs.getString("title"));
                item.addProperty("quantity", quantity);
                item.addProperty("price", price * quantity);
                result.addProperty("date", rs.getDate("saleDate").toString());

                items.add(item);

                total_amount += quantity;
                total_price += price * quantity;
            }
            System.out.println("Rs Deleted");
            result.addProperty("total_amount", total_amount);
            result.addProperty("total_price", total_price);
            result.addProperty("order_id", order_id);
            result.add("items", items);

            out.write(result.toString());

            rs.close();
            statement.close();

            response.setStatus(200);


        } catch (Exception e) {
            System.err.println("/api/order [Get]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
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

        String query = "select * from creditcards\n" +
                "where firstName = ?\n" +
                "and lastName = ?\n" +
                "and replace(id, ' ', '') = replace(?, ' ', '')\n" +
                "and expiration like ?";

        String insert_query = "INSERT INTO sales (orderId, customerId, movieId, quantity, saleDate) VALUES (?, ?, ?, ?, ?)";

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        JsonObject data = JsonParser.parseString(sb.toString()).getAsJsonObject();
        String first_name = data.get("first_name").getAsString();
        String last_name = data.get("last_name").getAsString();
        String card_number = data.get("card_number").getAsString();
        String month = data.get("month").getAsString();
        String year = data.get("year").getAsString();

        System.out.println("/api/order [Post]: " +
                "first_name:" + first_name +
                "; last_name:" + last_name +
                "; card_number:" + card_number +
                "; exp:" + year + "-" + month
        );

        try (Connection conn = writeDataSource.getConnection();
            PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setString(1, first_name);
            statement.setString(2, last_name);
            statement.setString(3, card_number);
            statement.setString(4, year + "-" + month + "%");


            ResultSet rs = statement.executeQuery();

            if (!rs.next()) {
                rs.close();
                throw new IOException("Card not found");
            }

            Type cartType = new TypeToken<Map<String, CartItem>>(){}.getType();
            String cartJson = RedisUtil.get("cart:" + sessionId);
            Map<String, CartItem> cart;

//            HttpSession session = request.getSession();
//            Map<String, CartItem> cart = (Map<String, CartItem>) session.getAttribute("cart");

            if (cartJson != null) {
                cart = gson.fromJson(cartJson, cartType);
                String order_id = OrderIdGenerator.generateOrderId();
                JsonObject session_info = gson.fromJson(RedisUtil.get("session:" + sessionId),  JsonObject.class);
                int user_id = session_info.get("userId").getAsInt();
                LocalDate today = LocalDate.now();

                JsonObject result = new JsonObject();
                JsonArray items = new JsonArray();
                double total = 0;
                int qty = 0;

                try (PreparedStatement insert_statement = conn.prepareStatement(insert_query)) {
                    java.sql.Date sqlDate = java.sql.Date.valueOf(today);

                    for (Map.Entry<String, CartItem> entry : cart.entrySet()) {
                        String movieId = entry.getKey();
                        CartItem item = entry.getValue();

                        insert_statement.setString(1, order_id);
                        insert_statement.setInt(2, user_id);
                        insert_statement.setString(3, movieId);
                        insert_statement.setInt(4, item.getQty());
                        insert_statement.setDate(5, sqlDate);

                        insert_statement.addBatch();

                        double price = item.getPrice();
                        int amount = item.getQty();
                        JsonObject obj = new JsonObject();

                        qty += amount;
                        total += price * amount;
                        obj.addProperty("id", movieId);
                        obj.addProperty("title", item.getTitle());
                        obj.addProperty("amount", amount);
                        obj.addProperty("price", price);

                        items.add(obj);
                    }
                    result.add("items", items);
                    result.addProperty("total", total);
                    result.addProperty("qty", qty);
                    result.addProperty("order_id", order_id);

                    insert_statement.executeBatch();
                } catch (Exception e) {
                    throw new IOException("Error while finalizing order");
                }

                out.write(result.toString());
            }
            statement.close();

            response.setStatus(200);


        } catch (Exception e) {
            System.err.println("/api/order [Post]: " + e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}
