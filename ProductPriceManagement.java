
import java.sql.*;
import java.util.*;

class Product {
    int productId;
    String productName;
    double price;
    int stockQuantity;

    Product(int productId, String productName, double price, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String toString() {
        return productId + " " + productName + " " + price + " " + stockQuantity;
    }
}

public class ProductPriceManagement {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/ShoppingDB2";
        String username = "root";
        String password = "keerthu@8889";

        ArrayList<Product> products = new ArrayList<>();
        HashMap<Integer, Double> prices = new HashMap<>();

        Scanner sc = new Scanner(System.in);

        try {
            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected Successfully!");

            String query = "SELECT * FROM product_details";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                Product p = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("stock_quantity")
                );

                products.add(p);
                prices.put(p.productId, p.price);
            }

            System.out.println("\nAll Products:");
            for (Product p : products) {
                System.out.println(p);
            }

            System.out.print("\nEnter Product ID to search price: ");
            int searchId = sc.nextInt();

            if (prices.containsKey(searchId)) {
                System.out.println("Product Price: " + prices.get(searchId));
            } else {
                System.out.println("Product Not Found!");
            }

            System.out.println("\nProducts costing more than 5000:");

            for (Product p : products) {
                if (p.price > 5000) {
                    System.out.println(p);
                }
            }

            System.out.print("\nEnter Product ID to update price: ");
            int updateId = sc.nextInt();

            if (prices.containsKey(updateId)) {

                System.out.print("Enter New Price: ");
                double newPrice = sc.nextDouble();

                String update = "UPDATE product_details SET price = ? WHERE product_id = ?";

                PreparedStatement ps = con.prepareStatement(update);
                ps.setDouble(1, newPrice);
                ps.setInt(2, updateId);

                ps.executeUpdate();

                for (Product p : products) {
                    if (p.productId == updateId) {
                        p.price = newPrice;
                        break;
                    }
                }

                prices.put(updateId, newPrice);

                System.out.println("Product Price Updated Successfully!");

                ps.close();

            } else {
                System.out.println("Product Not Found!");
            }

            System.out.println("\nFinal Product List:");

            for (Product p : products) {
                System.out.println(p);
            }

            System.out.println("\nUpdated HashMap:");
            System.out.println(prices);

            rs.close();
            st.close();
            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
