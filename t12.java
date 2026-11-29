import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

class Employee {
    private int employeeId;
    private String employeeName;
    private String department;
    private double salary;

    public Employee() {
    }

    public Employee(int employeeId, String employeeName, String department, double salary) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.salary = salary;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Dept: %s | Salary: %.2f",
                employeeId, employeeName, department, salary);
    }
}

public class t12 {
    private static final String URL = "jdbc:mysql://localhost:3306/emp_map_db";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void insertEmployee(Employee emp) {
        String sql = "INSERT INTO employees (employee_id, employee_name, department, salary) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, emp.getEmployeeId());
            pstmt.setString(2, emp.getEmployeeName());
            pstmt.setString(3, emp.getDepartment());
            pstmt.setDouble(4, emp.getSalary());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static HashMap<Integer, Employee> loadEmployeesIntoMap() {
        HashMap<Integer, Employee> map = new HashMap<>();
        String sql = "SELECT employee_id, employee_name, department, salary FROM employees";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("employee_id"),
                        rs.getString("employee_name"),
                        rs.getString("department"),
                        rs.getDouble("salary")
                );
                map.put(emp.getEmployeeId(), emp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public static void displayAllUsingEntrySet(HashMap<Integer, Employee> map) {
        for (Map.Entry<Integer, Employee> entry : map.entrySet()) {
            System.out.println("Key: " + entry.getKey() + " -> " + entry.getValue());
        }
    }

    public static Employee searchByIdUsingGet(HashMap<Integer, Employee> map, int empId) {
        return map.get(empId);
    }

    public static boolean checkIdExistsUsingContainsKey(HashMap<Integer, Employee> map, int empId) {
        return map.containsKey(empId);
    }

    public static boolean updateSalaryInDbAndMap(HashMap<Integer, Employee> map, int empId, double newSalary) {
        String sql = "UPDATE employees SET salary = ? WHERE employee_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newSalary);
            pstmt.setInt(2, empId);
            if (pstmt.executeUpdate() > 0) {
                if (map.containsKey(empId)) {
                    map.get(empId).setSalary(newSalary);
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static Employee removeEmployeeUsingRemove(HashMap<Integer, Employee> map, int empId) {
        return map.remove(empId);
    }

    public static void displayByDepartment(HashMap<Integer, Employee> map, String deptName) {
        for (Employee emp : map.values()) {
            if (emp.getDepartment().equalsIgnoreCase(deptName)) {
                System.out.println(emp);
            }
        }
    }

    public static void main(String[] args) {
        insertEmployee(new Employee(101, "Keerthu", "Engineering", 75000.0));
        insertEmployee(new Employee(102, "Arjun", "Engineering", 68000.0));
        insertEmployee(new Employee(103, "Meera", "HR", 55000.0));

        HashMap<Integer, Employee> employeeMap = loadEmployeesIntoMap();

        System.out.println("--- All Employees (entrySet) ---");
        displayAllUsingEntrySet(employeeMap);

        System.out.println("\n--- Search ID 102 (get) ---");
        System.out.println(searchByIdUsingGet(employeeMap, 102));

        System.out.println("\n--- Check ID 105 Exists (containsKey) ---");
        System.out.println(checkIdExistsUsingContainsKey(employeeMap, 105));

        System.out.println("\n--- Update Salary for ID 101 ---");
        updateSalaryInDbAndMap(employeeMap, 101, 82000.0);
        System.out.println(searchByIdUsingGet(employeeMap, 101));

        System.out.println("\n--- Employees in Engineering ---");
        displayByDepartment(employeeMap, "Engineering");

        System.out.println("\n--- Remove ID 103 from Map (remove) ---");
        Employee removed = removeEmployeeUsingRemove(employeeMap, 103);
        System.out.println("Removed: " + removed);
        System.out.println("Remaining count in map: " + employeeMap.size());
    }
}