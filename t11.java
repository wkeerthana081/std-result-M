import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class Student {
    private int studentId;
    private String studentName;
    private String department;
    private int age;
    private double marks;

    public Student() {
    }

    public Student(int studentId, String studentName, String department, int age, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.age = age;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Dept: %s | Age: %d | Marks: %.2f",
                studentId, studentName, department, age, marks);
    }
}

public class t11 {
    private static final String URL = "jdbc:mysql://localhost:3306/college_db";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void insertStudent(Student s) {
        String sql = "INSERT INTO students (student_id, student_name, department, age, marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getStudentId());
            pstmt.setString(2, s.getStudentName());
            pstmt.setString(3, s.getDepartment());
            pstmt.setInt(4, s.getAge());
            pstmt.setDouble(5, s.getMarks());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Student> retrieveAllStudents() {
        ArrayList<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, student_name, department, age, marks FROM students";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("department"),
                        rs.getInt("age"),
                        rs.getDouble("marks")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void displayAllStudents(List<Student> students) {
        for (Student s : students) {
            System.out.println(s);
        }
    }

    public static Student searchById(List<Student> students, int studentId) {
        for (Student s : students) {
            if (s.getStudentId() == studentId) {
                return s;
            }
        }
        return null;
    }

    public static void displayByDepartment(List<Student> students, String department) {
        for (Student s : students) {
            if (s.getDepartment().equalsIgnoreCase(department)) {
                System.out.println(s);
            }
        }
    }

    public static boolean updateMarksInDbAndList(List<Student> students, int studentId, double newMarks) {
        String sql = "UPDATE students SET marks = ? WHERE student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newMarks);
            pstmt.setInt(2, studentId);
            if (pstmt.executeUpdate() > 0) {
                Student s = searchById(students, studentId);
                if (s != null) {
                    s.setMarks(newMarks);
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean deleteStudentFromDbAndList(List<Student> students, int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            if (pstmt.executeUpdate() > 0) {
                Iterator<Student> it = students.iterator();
                while (it.hasNext()) {
                    if (it.next().getStudentId() == studentId) {
                        it.remove();
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        insertStudent(new Student(1, "Keerthu", "CSE", 20, 88.5));
        insertStudent(new Student(2, "Varun", "CSE", 21, 79.0));
        insertStudent(new Student(3, "Anitha", "ECE", 20, 91.0));

        ArrayList<Student> students = retrieveAllStudents();

        System.out.println("--- All Students ---");
        displayAllStudents(students);

        System.out.println("\n--- Search Student ID 2 ---");
        Student found = searchById(students, 2);
        System.out.println(found != null ? found : "Not found");

        System.out.println("\n--- Students in CSE ---");
        displayByDepartment(students, "CSE");

        System.out.println("\n--- Update Marks for Student ID 2 ---");
        updateMarksInDbAndList(students, 2, 85.0);
        System.out.println(searchById(students, 2));

        System.out.println("\n--- Delete Student ID 3 ---");
        if (deleteStudentFromDbAndList(students, 3)) {
            System.out.println("Deleted student ID 3.");
        }

        System.out.println("\nTotal number of students: " + students.size());
    }
}
