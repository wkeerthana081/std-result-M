import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

abstract class Vehicle {
    private int vehicleId;
    private String vehicleName;
    private String vehicleType;
    private double rentPerDay;
    private String availability;

    public Vehicle(int vehicleId, String vehicleName, String vehicleType, double rentPerDay, String availability) {
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.vehicleType = vehicleType;
        this.rentPerDay = rentPerDay;
        this.availability = availability;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getRentPerDay() {
        return rentPerDay;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public abstract double calculateRent(int days);
}

class Car extends Vehicle {
    public Car(int vehicleId, String vehicleName, double rentPerDay, String availability) {
        super(vehicleId, vehicleName, "Car", rentPerDay, availability);
    }

    @Override
    public double calculateRent(int days) {
        return getRentPerDay() * days;
    }
}

class Bike extends Vehicle {
    public Bike(int vehicleId, String vehicleName, double rentPerDay, String availability) {
        super(vehicleId, vehicleName, "Bike", rentPerDay, availability);
    }

    @Override
    public double calculateRent(int days) {
        return (getRentPerDay() * days) * 0.90;
    }
}

class Truck extends Vehicle {
    public Truck(int vehicleId, String vehicleName, double rentPerDay, String availability) {
        super(vehicleId, vehicleName, "Truck", rentPerDay, availability);
    }

    @Override
    public double calculateRent(int days) {
        return (getRentPerDay() * days) + 500.0;
    }
}

class VehicleDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/vehicledb";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private Vehicle createVehicleByType(int id, String name, String type, double rent, String avail) {
        if ("Car".equalsIgnoreCase(type)) {
            return new Car(id, name, rent, avail);
        } else if ("Bike".equalsIgnoreCase(type)) {
            return new Bike(id, name, rent, avail);
        } else {
            return new Truck(id, name, rent, avail);
        }
    }

    public void insertVehicle(Vehicle v) {
        String sql = "INSERT INTO vehicles (vehicleId, vehicleName, vehicleType, rentPerDay, availability) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getVehicleId());
            pstmt.setString(2, v.getVehicleName());
            pstmt.setString(3, v.getVehicleType());
            pstmt.setDouble(4, v.getRentPerDay());
            pstmt.setString(5, v.getAvailability());
            pstmt.executeUpdate();
            System.out.println("Inserted: " + v.getVehicleName());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Vehicle> getAvailableVehicles() {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE availability = 'Available'";
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(createVehicleByType(
                        rs.getInt("vehicleId"),
                        rs.getString("vehicleName"),
                        rs.getString("vehicleType"),
                        rs.getDouble("rentPerDay"),
                        rs.getString("availability")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Vehicle searchVehicleById(int vehicleId) {
        String sql = "SELECT * FROM vehicles WHERE vehicleId = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createVehicleByType(
                            rs.getInt("vehicleId"),
                            rs.getString("vehicleName"),
                            rs.getString("vehicleType"),
                            rs.getDouble("rentPerDay"),
                            rs.getString("availability")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateAvailability(int vehicleId, String newAvailability) {
        String sql = "UPDATE vehicles SET availability = ? WHERE vehicleId = ?";
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newAvailability);
            pstmt.setInt(2, vehicleId);
            if (pstmt.executeUpdate() > 0) {
                System.out.println("Updated availability for ID " + vehicleId + " to " + newAvailability);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(createVehicleByType(
                        rs.getInt("vehicleId"),
                        rs.getString("vehicleName"),
                        rs.getString("vehicleType"),
                        rs.getDouble("rentPerDay"),
                        rs.getString("availability")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}

public class t10 {
    public static void main(String[] args) {
        VehicleDAO dao = new VehicleDAO();

        dao.insertVehicle(new Car(1, "Range Rover", 2000.0, "Available"));
        dao.insertVehicle(new Bike(2, "Royal Enfield", 800.0, "Available"));
        dao.insertVehicle(new Truck(3, "Tata Ace", 3500.0, "Available"));

        System.out.println("\n--- Available Vehicles ---");
        for (Vehicle v : dao.getAvailableVehicles()) {
            System.out.println(v.getVehicleId() + " | " + v.getVehicleName() + " | " + v.getVehicleType());
        }

        System.out.println("\n--- Search Vehicle ID 2 ---");
        Vehicle found = dao.searchVehicleById(2);
        if (found != null) {
            System.out.println("Found: " + found.getVehicleName() + " (" + found.getAvailability() + ")");
        }

        System.out.println("\n--- Renting Vehicle ID 2 ---");
        dao.updateAvailability(2, "Rented");

        System.out.println("\n--- Rental Charges for 3 Days (Polymorphism) ---");
        int days = 3;
        for (Vehicle v : dao.getAllVehicles()) {
            System.out.printf("%s (%s): %.2f%n", v.getVehicleName(), v.getVehicleType(), v.calculateRent(days));
        }
    }
}