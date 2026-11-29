import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class StudentResult {
    private int resultId;
    private int studentId;
    private String studentName;
    private String subject;
    private int marks;
    private String results;

    public StudentResult() {
    }

    public StudentResult(int resultId, int studentId, String studentName, String subject, int marks, String results) {
        this.resultId = resultId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.results = results;
    }

    public StudentResult(int studentId, String studentName, String subject, int marks, String results) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.results = results;
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getMarks() {
        return marks;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    public String getResults() {
        return results;
    }

    public void setResults(String results) {
        this.results = results;
    }
}

interface ResultOperations {
    boolean insertMarks(StudentResult studentResult);
    List<StudentResult> retrieveMarksByStudentId(int studentId);
    boolean updateMarks(int studentId, String subject, int newMarks, String newResults);
    List<StudentResult> getStudentsAbove80();
    double getAverageMarks();
    int getHighestMarks();
}

class ResultDAO implements ResultOperations {
    private static final String URL = "jdbc:mysql://localhost:3306/exam";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private int getNextResultId(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(resultId), 0) + 1 AS next_id FROM exam_results";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("next_id");
            }
        }
        return 1;
    }

    @Override
    public boolean insertMarks(StudentResult studentResult) {
        String sql = "INSERT INTO exam_results (resultId, studentId, studentName, subject, marks, results) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int nextId = studentResult.getResultId() > 0 ? studentResult.getResultId() : getNextResultId(conn);
            pstmt.setInt(1, nextId);
            pstmt.setInt(2, studentResult.getStudentId());
            pstmt.setString(3, studentResult.getStudentName());
            pstmt.setString(4, studentResult.getSubject());
            pstmt.setInt(5, studentResult.getMarks());
            pstmt.setString(6, studentResult.getResults());

            if (pstmt.executeUpdate() > 0) {
                studentResult.setResultId(nextId);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<StudentResult> retrieveMarksByStudentId(int studentId) {
        List<StudentResult> list = new ArrayList<>();
        String sql = "SELECT resultId, studentId, studentName, subject, marks, results FROM exam_results WHERE studentId = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StudentResult(
                            rs.getInt("resultId"),
                            rs.getInt("studentId"),
                            rs.getString("studentName"),
                            rs.getString("subject"),
                            rs.getInt("marks"),
                            rs.getString("results")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateMarks(int studentId, String subject, int newMarks, String newResults) {
        String sql = "UPDATE exam_results SET marks = ?, results = ? WHERE studentId = ? AND subject = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newMarks);
            pstmt.setString(2, newResults);
            pstmt.setInt(3, studentId);
            pstmt.setString(4, subject);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<StudentResult> getStudentsAbove80() {
        List<StudentResult> list = new ArrayList<>();
        String sql = "SELECT resultId, studentId, studentName, subject, marks, results FROM exam_results WHERE marks > 80";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new StudentResult(
                        rs.getInt("resultId"),
                        rs.getInt("studentId"),
                        rs.getString("studentName"),
                        rs.getString("subject"),
                        rs.getInt("marks"),
                        rs.getString("results")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public double getAverageMarks() {
        String sql = "SELECT AVG(marks) AS avg_marks FROM exam_results";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("avg_marks");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public int getHighestMarks() {
        String sql = "SELECT MAX(marks) AS max_marks FROM exam_results";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("max_marks");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}

public class t9 {
    public static void main(String[] args) {
        ResultOperations dao = new ResultDAO();

        StudentResult r1 = new StudentResult(101, "Keerthu", "Java", 92, "Pass");
        StudentResult r2 = new StudentResult(101, "Keerthu", "SQL", 85, "Pass");
        StudentResult r3 = new StudentResult(102, "Rohan", "Java", 74, "Pass");

        dao.insertMarks(r1);
        dao.insertMarks(r2);
        dao.insertMarks(r3);

        System.out.println("--- Marks for Student ID 101 ---");
        for (StudentResult sr : dao.retrieveMarksByStudentId(101)) {
            System.out.printf("Result ID: %d | Student ID: %d | Name: %s | Subject: %s | Marks: %d | Result: %s%n",
                    sr.getResultId(), sr.getStudentId(), sr.getStudentName(), sr.getSubject(), sr.getMarks(), sr.getResults());
        }

        dao.updateMarks(102, "Java", 88, "Pass");

        System.out.println("\n--- Students Scoring Above 80 ---");
        for (StudentResult sr : dao.getStudentsAbove80()) {
            System.out.printf("Result ID: %d | Student ID: %d | Name: %s | Subject: %s | Marks: %d | Result: %s%n",
                    sr.getResultId(), sr.getStudentId(), sr.getStudentName(), sr.getSubject(), sr.getMarks(), sr.getResults());
        }

        System.out.printf("%nAverage Marks: %.2f%n", dao.getAverageMarks());
        System.out.println("Highest Marks: " + dao.getHighestMarks());
    }
}