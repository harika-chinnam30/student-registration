import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private Connection conn = DBConnection.getConnection();

    // Register a new student
    public boolean registerStudent(String studentId, String name, String email,
                                    String password, String department, int year) {
        String sql = "INSERT INTO students (student_id, name, email, password, department, year) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, department);
            ps.setInt(6, year);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("❌ Student ID or Email already exists!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Login - check email and password
    public Student login(String email, String password) {
        String sql = "SELECT * FROM students WHERE email = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(
                    rs.getInt("id"),
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("department"),
                    rs.getInt("year")
                );
            } else {
                System.out.println("❌ Invalid email or password!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get student by DB id
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Student(
                rs.getInt("id"), rs.getString("student_id"),
                rs.getString("name"), rs.getString("email"),
                rs.getString("password"), rs.getString("department"),
                rs.getInt("year"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Get all students
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                    rs.getInt("id"), rs.getString("student_id"),
                    rs.getString("name"), rs.getString("email"),
                    rs.getString("password"), rs.getString("department"),
                    rs.getInt("year")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Delete student by DB id (deletes registrations first)
    public boolean deleteStudent(int id) {
        try {
            // Step 1: Delete all registrations for this student first
            String deleteReg = "DELETE FROM registrations WHERE student_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteReg)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            // Step 2: Now delete the student
            String deleteStudent = "DELETE FROM students WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteStudent)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                return rows > 0;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error deleting account: " + e.getMessage());
        }
        return false;
    }

    // Change student password
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        String checkSql = "SELECT id FROM students WHERE id = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, id);
            ps.setString(2, oldPassword);
            if (!ps.executeQuery().next()) {
                System.out.println("❌ Old password is incorrect!");
                return false;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }

        String sql = "UPDATE students SET password = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, id);
            ps.executeUpdate();
            System.out.println("✅ Password changed successfully!");
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Search student by name or student ID
    public List<Student> searchStudents(String keyword) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE LOWER(name) LIKE ? OR LOWER(student_id) LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String k = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(
                    rs.getInt("id"), rs.getString("student_id"),
                    rs.getString("name"), rs.getString("email"),
                    rs.getString("password"), rs.getString("department"),
                    rs.getInt("year")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}