import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;

public class t13 {
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void insertProduct(int productId, String productName, String category, double price) {
        String sql = "INSERT INTO products (product_id, product_name, category, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, productName);
            pstmt.setString(3, category);
            pstmt.setDouble(4, price);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static HashSet<String> retrieveCategoriesFromDb() {
        HashSet<String> categories = new HashSet<>();
        String sql = "SELECT category FROM products";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String category = rs.getString("category");
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category.trim());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public static void displayCategories(HashSet<String> categories) {
        for (String cat : categories) {
            System.out.println("- " + cat);
        }
    }

    public static boolean categoryExists(HashSet<String> categories, String category) {
        return categories.contains(category);
    }

    public static boolean addCategory(HashSet<String> categories, String category) {
        return categories.add(category);
    }

    public static boolean removeCategory(HashSet<String> categories, String category) {
        return categories.remove(category);
    }

    public static void main(String[] args) {
        insertProduct(1, "Laptop", "Electronics", 55000.0);
        insertProduct(2, "Headphones", "Electronics", 2000.0);
        insertProduct(3, "T-Shirt", "Clothing", 799.0);
        insertProduct(4, "Novel", "Books", 450.0);

        HashSet<String> categories = retrieveCategoriesFromDb();

        System.out.println("--- Unique Categories (No Duplicates) ---");
        displayCategories(categories);

        System.out.println("\nContains 'Electronics'? " + categoryExists(categories, "Electronics"));
        System.out.println("Contains 'Toys'? " + categoryExists(categories, "Toys"));

        System.out.println("\n--- Adding 'Footwear' ---");
        addCategory(categories, "Footwear");
        displayCategories(categories);

        System.out.println("\n--- Removing 'Books' ---");
        removeCategory(categories, "Books");
        displayCategories(categories);

        System.out.println("\nTotal unique categories: " + categories.size());
    }
}