
import java.sql.*;
import java.util.*;

public class EmployeeSalaryRanking {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/EmployeeDB2";
        String username = "root";
        String password = "keerthu@8889";

        TreeMap<Integer, Double> employees = new TreeMap<>();

        Scanner sc = new Scanner(System.in);

        try {
            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected Successfully!");

            String query = "SELECT * FROM employee_salary";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                int id = rs.getInt("employee_id");
                double salary = rs.getDouble("salary");

                employees.put(id, salary);
            }

            System.out.println("\nEmployee Salaries:");
            System.out.println(employees);

            System.out.print("\nEnter Employee ID to search: ");
            int searchId = sc.nextInt();

            if (employees.containsKey(searchId)) {
                System.out.println("Employee Salary: " + employees.get(searchId));
            } else {
                System.out.println("Employee Not Found!");
            }

            double highest = Collections.max(employees.values());
            double lowest = Collections.min(employees.values());

            System.out.println("\nHighest Salary: " + highest);
            System.out.println("Lowest Salary: " + lowest);

            double total = 0;

            for (double salary : employees.values()) {
                total += salary;
            }

            double average = total / employees.size();

            System.out.println("Average Salary: " + average);

            System.out.println("\nEmployees Earning Above 50000:");

            for (Map.Entry<Integer, Double> entry : employees.entrySet()) {
                if (entry.getValue() > 50000) {
                    System.out.println(entry.getKey() + " : " + entry.getValue());
                }
            }

            System.out.print("\nEnter Employee ID to update salary: ");
            int updateId = sc.nextInt();

            if (employees.containsKey(updateId)) {

                System.out.print("Enter New Salary: ");
                double newSalary = sc.nextDouble();

                String update = "UPDATE employee_salary SET salary = ? WHERE employee_id = ?";

                PreparedStatement ps = con.prepareStatement(update);
                ps.setDouble(1, newSalary);
                ps.setInt(2, updateId);

                ps.executeUpdate();

                employees.put(updateId, newSalary);

                System.out.println("Salary Updated Successfully!");

                ps.close();

            } else {
                System.out.println("Employee Not Found!");
            }

            System.out.println("\nFinal Employee Salary Records:");

            for (Map.Entry<Integer, Double> entry : employees.entrySet()) {
                System.out.println(entry.getKey() + " : " + entry.getValue());
            }

            rs.close();
            st.close();
            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
