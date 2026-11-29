
import java.sql.*;
import java.util.*;

public class StudentAcademicManagement {

    static String url = "jdbc:mysql://localhost:3306/StudentAcademicDB2";
    static String username = "root";
    static String password = "keerthu@88891";

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    static ArrayList<Student> students = new ArrayList<>();
    static ArrayList<StudentMarks> marksList = new ArrayList<>();

    static HashSet<String> departments = new HashSet<>();
    static HashMap<Integer, String> studentMap = new HashMap<>();
    static TreeSet<Integer> sortedMarks = new TreeSet<>();

    // Student class
    static class Student {
        int id, age;
        String name, department;

        Student(int id, String name, String department, int age) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.age = age;
        }

        public String toString() {
            return id + " " + name + " " + department + " " + age;
        }
    }

    // StudentMarks class
    static class StudentMarks {
        int markId, studentId, marks;
        String subject;

        StudentMarks(int markId, int studentId, String subject, int marks) {
            this.markId = markId;
            this.studentId = studentId;
            this.subject = subject;
            this.marks = marks;
        }
    }

    // Database connection
    static void connect() throws SQLException {
        con = DriverManager.getConnection(url, username, password);
        System.out.println("Database Connected Successfully!");
    }

    // Retrieve data using JDBC and collections
    static void loadData() throws SQLException {

        students.clear();
        marksList.clear();
        departments.clear();
        studentMap.clear();
        sortedMarks.clear();

        String sql = "SELECT * FROM student_records2";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Student s = new Student(
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getString("department"),
                    rs.getInt("age")
                );

                students.add(s);
                departments.add(s.department);
                studentMap.put(s.id, s.name);
            }
        }

        String sql2 = "SELECT * FROM student_marks2";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql2)) {

            while (rs.next()) {

                StudentMarks m = new StudentMarks(
                    rs.getInt("mark_id"),
                    rs.getInt("student_id"),
                    rs.getString("subject"),
                    rs.getInt("marks")
                );

                marksList.add(m);
                sortedMarks.add(m.marks);
            }
        }
    }

    // Display all students
    static void displayStudents() {

        System.out.println("\n--- ALL STUDENTS ---");

        for (Student s : students) {
            System.out.println(s);
        }
    }

    // Search student using HashMap
    static void searchStudent() {

        System.out.print("Enter Student ID: ");
        int id = sc.nextInt();

        if (studentMap.containsKey(id)) {
            System.out.println("Student Name: " + studentMap.get(id));
        } else {
            System.out.println("Student Not Found!");
        }
    }

    // Display unique departments
    static void displayDepartments() {

        System.out.println("\n--- UNIQUE DEPARTMENTS ---");

        for (String d : departments) {
            System.out.println(d);
        }
    }

    // Display unique sorted marks
    static void displaySortedMarks() {

        System.out.println("\n--- SORTED UNIQUE MARKS ---");

        for (int m : sortedMarks) {
            System.out.println(m);
        }
    }

    // Calculate average
    static void calculateAverage() {

        if (marksList.isEmpty()) {
            System.out.println("No marks available!");
            return;
        }

        int total = 0;

        for (StudentMarks m : marksList) {
            total += m.marks;
        }

        double average = (double) total / marksList.size();

        System.out.println("Average Marks: " + average);
    }

    // Display students scoring above 80
    static void displayAbove80() {

        System.out.println("\n--- STUDENTS ABOVE 80 ---");

        for (StudentMarks m : marksList) {

            if (m.marks > 80) {

                System.out.println(
                    studentMap.get(m.studentId) +
                    " - " + m.subject +
                    " - " + m.marks
                );
            }
        }
    }

    // Update marks using PreparedStatement
    static void updateMarks() throws SQLException {

        System.out.print("Enter Mark ID: ");
        int id = sc.nextInt();

        System.out.print("Enter New Marks: ");
        int newMarks = sc.nextInt();

        String sql = "UPDATE student_marks2 SET marks=? WHERE mark_id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, newMarks);
            ps.setInt(2, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Marks Updated Successfully!");
                loadData();
            } else {
                System.out.println("Mark ID Not Found!");
            }
        }
    }

    // Delete student
    static void deleteStudent() throws SQLException {

        System.out.print("Enter Student ID: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM student_records2 WHERE student_id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Student Deleted Successfully!");
                loadData();
            } else {
                System.out.println("Student Not Found!");
            }
        }
    }

    // Generate complete academic report
    static void academicReport() {

        System.out.println("\n===== STUDENT ACADEMIC REPORT =====");

        for (Student s : students) {

            System.out.println("\nStudent ID: " + s.id);
            System.out.println("Name: " + s.name);
            System.out.println("Department: " + s.department);
            System.out.println("Age: " + s.age);

            int total = 0;
            int count = 0;

            System.out.println("Subject Marks:");

            for (StudentMarks m : marksList) {

                if (m.studentId == s.id) {

                    System.out.println(m.subject + ": " + m.marks);

                    total += m.marks;
                    count++;
                }
            }

            if (count > 0) {
                System.out.println("Average: " + (double) total / count);
            } else {
                System.out.println("No marks available");
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        try {

            connect();
            loadData();

            int choice;

            do {

                System.out.println("\n===== STUDENT ACADEMIC MANAGEMENT =====");
                System.out.println("1. Display All Students");
                System.out.println("2. Search Student");
                System.out.println("3. Display Unique Departments");
                System.out.println("4. Display Unique Sorted Marks");
                System.out.println("5. Calculate Average Marks");
                System.out.println("6. Display Students Above 80");
                System.out.println("7. Update Student Marks");
                System.out.println("8. Delete Student");
                System.out.println("9. Generate Academic Report");
                System.out.println("0. Exit");

                System.out.print("Enter Your Choice: ");
                choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        displayStudents();
                        break;

                    case 2:
                        searchStudent();
                        break;

                    case 3:
                        displayDepartments();
                        break;

                    case 4:
                        displaySortedMarks();
                        break;

                    case 5:
                        calculateAverage();
                        break;

                    case 6:
                        displayAbove80();
                        break;

                    case 7:
                        updateMarks();
                        break;

                    case 8:
                        deleteStudent();
                        break;

                    case 9:
                        academicReport();
                        break;

                    case 0:
                        System.out.println("Program Exited!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } while (choice != 0);

            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
