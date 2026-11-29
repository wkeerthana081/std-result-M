import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

class Customer {
    private int customerId;
    private String customerName;
    private String phoneNumber;
    private String city;

    public Customer(int customerId, String customerName, String phoneNumber, String city) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.city = city;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return String.format("Customer [ID=%d, Name=%s, Phone=%s, City=%s]",
                customerId, customerName, phoneNumber, city);
    }
}

public class t14 {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/customer_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_password";

    public static void main(String[] args) {
        TreeMap<Integer, Customer> customerMap = new TreeMap<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to MySQL database successfully.");

            insertCustomer(conn, customerMap, 102, "Ananya Iyer", "9822334455", "Chennai");
            loadCustomersFromDatabase(conn, customerMap);

            System.out.println("\n=== 5. Customers in Ascending Order of Customer ID ===");
            displayAllCustomers(customerMap);

            System.out.print("\n=== 6. Search Customer ===\nEnter Customer ID to search: ");
            int searchId = scanner.nextInt();
            searchCustomerById(customerMap, searchId);

            System.out.println("\n=== 7. First and Last Customer ===");
            displayFirstAndLastCustomer(customerMap);

            System.out.print("\n=== 8. Update Customer Phone Number ===\nEnter Customer ID to update: ");
            int updateId = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter new phone number: ");
            String newPhone = scanner.nextLine();
            updateCustomerPhone(conn, customerMap, updateId, newPhone);

            System.out.println("\n=== 9. All Customers Using entrySet() ===");
            displayAllCustomers(customerMap);

            System.out.println("\n=== 10. Total Number of Customers ===");
            System.out.println("Total Customers: " + customerMap.size());

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertCustomer(Connection conn, TreeMap<Integer, Customer> customerMap,
                                       int id, String name, String phone, String city) throws SQLException {
        String insertSql = "INSERT IGNORE INTO customers (customer_id, customer_name, phone_number, city) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, phone);
            pstmt.setString(4, city);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                customerMap.put(id, new Customer(id, name, phone, city));
            }
        }
    }

    private static void loadCustomersFromDatabase(Connection conn, TreeMap<Integer, Customer> customerMap) throws SQLException {
        String selectSql = "SELECT customer_id, customer_name, phone_number, city FROM customers";
        try (PreparedStatement pstmt = conn.prepareStatement(selectSql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("customer_id");
                String name = rs.getString("customer_name");
                String phone = rs.getString("phone_number");
                String city = rs.getString("city");

                Customer customer = new Customer(id, name, phone, city);
                customerMap.put(id, customer);
            }
        }
    }

    private static void searchCustomerById(TreeMap<Integer, Customer> customerMap, int customerId) {
        Customer customer = customerMap.get(customerId);
        if (customer != null) {
            System.out.println("Customer Found: " + customer);
        } else {
            System.out.println("No customer found with ID: " + customerId);
        }
    }

    private static void displayFirstAndLastCustomer(TreeMap<Integer, Customer> customerMap) {
        if (customerMap.isEmpty()) {
            System.out.println("Directory is empty.");
            return;
        }
        Integer firstId = customerMap.firstKey();
        Integer lastId = customerMap.lastKey();
        System.out.println("First Customer (ID " + firstId + "): " + customerMap.get(firstId));
        System.out.println("Last Customer  (ID " + lastId + "): " + customerMap.get(lastId));
    }

    private static void updateCustomerPhone(Connection conn, TreeMap<Integer, Customer> customerMap,
                                            int customerId, String newPhone) throws SQLException {
        String updateSql = "UPDATE customers SET phone_number = ? WHERE customer_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, newPhone);
            pstmt.setInt(2, customerId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                Customer customer = customerMap.get(customerId);
                if (customer != null) {
                    customer.setPhoneNumber(newPhone);
                }
                System.out.println("Phone number updated successfully in both MySQL and TreeMap.");
            } else {
                System.out.println("Customer ID " + customerId + " not found in database.");
            }
        }
    }

    private static void displayAllCustomers(TreeMap<Integer, Customer> customerMap) {
        if (customerMap.isEmpty()) {
            System.out.println("No customers to display.");
            return;
        }
        for (Map.Entry<Integer, Customer> entry : customerMap.entrySet()) {
            System.out.println("Key: " + entry.getKey() + " -> " + entry.getValue());
        }
    }
}