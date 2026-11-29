
import java.sql.*;
import java.util.*;

public class t15 {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/CollegeDB";
        String username = "root";
        String password = "keerthu@8889";

        LinkedHashSet<String> students = new LinkedHashSet<>();
        Scanner sc = new Scanner(System.in);

        try {
            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected Successfully!");

            String query = "SELECT student_name FROM students";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                students.add(rs.getString("student_name"));
            }

            System.out.println("Student Names: " + students);

            int choice;

            do {
                System.out.println("\n1. Display Student Names");
                System.out.println("2. Search Student Name");
                System.out.println("3. Add Student Name");
                System.out.println("4. Remove Student Name");
                System.out.println("5. Count Unique Names");
                System.out.println("6. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:
                        System.out.println("Student Names: " + students);
                        break;

                    case 2:
                        System.out.print("Enter name to search: ");
                        String search = sc.nextLine();

                        if (students.contains(search)) {
                            System.out.println("Student Found!");
                        } else {
                            System.out.println("Student Not Found!");
                        }
                        break;

                    case 3:
                        System.out.print("Enter Student ID: ");
                        int id = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Department: ");
                        String dept = sc.nextLine();

                        if (students.contains(name)) {
                            System.out.println("Name already exists!");
                        } else {
                            String insert = "INSERT INTO students VALUES (?, ?, ?)";

                            PreparedStatement ps = con.prepareStatement(insert);
                            ps.setInt(1, id);
                            ps.setString(2, name);
                            ps.setString(3, dept);

                            ps.executeUpdate();
                            students.add(name);

                            System.out.println("Student Added Successfully!");
                        }
                        break;

                    case 4:
                        System.out.print("Enter name to remove: ");
                        String remove = sc.nextLine();

                        if (students.remove(remove)) {
                            System.out.println("Student Removed Successfully!");
                        } else {
                            System.out.println("Student Not Found!");
                        }
                        break;

                    case 5:
                        System.out.println("Total Unique Names: " + students.size());
                        break;

                    case 6:
                        System.out.println("Program Exited!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } while (choice != 6);

            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
