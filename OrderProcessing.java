
import java.sql.*;
import java.util.*;

class Order {
    int orderId;
    String customerName;
    String productName;
    double totalAmount;
    String orderStatus;

    Order(int orderId, String customerName, String productName,
          double totalAmount, String orderStatus) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.productName = productName;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
    }

    public String toString() {
        return orderId + " " + customerName + " " + productName
                + " " + totalAmount + " " + orderStatus;
    }
}

public class OrderProcessing {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/OrdersDB2";
        String username = "root";
        String password = "keerthu@8889";

        LinkedHashMap<Integer, Order> orders = new LinkedHashMap<>();
        LinkedList<Order> pendingOrders = new LinkedList<>();

        try {
            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected Successfully!");

            String query = "SELECT * FROM order_records";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("order_id"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    rs.getDouble("total_amount"),
                    rs.getString("order_status")
                );

                orders.put(o.orderId, o);

                if (o.orderStatus.equalsIgnoreCase("Pending")) {
                    pendingOrders.add(o);
                }
            }

            System.out.println("\nAll Orders:");

            for (Order o : orders.values()) {
                System.out.println(o);
            }

            System.out.println("\nPending Orders:");

            for (Order o : pendingOrders) {
                System.out.println(o);
            }

            if (!pendingOrders.isEmpty()) {

                Order firstOrder = pendingOrders.getFirst();

                String update = "UPDATE order_records SET order_status = ? WHERE order_id = ?";

                PreparedStatement ps = con.prepareStatement(update);
                ps.setString(1, "Processed");
                ps.setInt(2, firstOrder.orderId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    Order processedOrder = pendingOrders.removeFirst();
                    processedOrder.orderStatus = "Processed";

                    System.out.println("\nProcessed Order:");
                    System.out.println(processedOrder);

                    System.out.println("\nOrder Processed Successfully!");
                }

                ps.close();

            } else {
                System.out.println("\nNo Pending Orders!");
            }

            System.out.println("\nRemaining Pending Orders:");

            for (Order o : pendingOrders) {
                System.out.println(o);
            }

            System.out.println("\nFinal Order List:");

            for (Order o : orders.values()) {
                System.out.println(o);
            }

            System.out.println("\nTotal Orders: " + orders.size());
            System.out.println("Remaining Pending Orders: " + pendingOrders.size());

            rs.close();
            st.close();
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
