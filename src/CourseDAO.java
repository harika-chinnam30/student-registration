import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    private Connection conn = DBConnection.getConnection();

    // Get all available courses (OPEN + seats available)
    public List<Course> getAvailableCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE status = 'OPEN' AND current_enrollment < max_capacity";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapCourse(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get all courses
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapCourse(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get course by ID
    public Course getCourseById(int id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCourse(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Add a new course
    public boolean addCourse(String code, String name, String instructor,
                              int credits, int maxCapacity, String schedule, String semester) {
        String sql = "INSERT INTO courses (course_code, course_name, instructor, credits, max_capacity, schedule, semester) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, instructor);
            ps.setInt(4, credits);
            ps.setInt(5, maxCapacity);
            ps.setString(6, schedule);
            ps.setString(7, semester);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("❌ Course code already exists!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Update enrollment count
    public void updateEnrollment(int courseId, int change) {
        String sql = "UPDATE courses SET current_enrollment = current_enrollment + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, change);
            ps.setInt(2, courseId);
            ps.executeUpdate();
            // Close course if full
            if (change > 0) {
                String checkSql = "UPDATE courses SET status = 'CLOSED' WHERE id = ? AND current_enrollment >= max_capacity";
                try (PreparedStatement ps2 = conn.prepareStatement(checkSql)) {
                    ps2.setInt(1, courseId);
                    ps2.executeUpdate();
                }
            } else {
                String openSql = "UPDATE courses SET status = 'OPEN' WHERE id = ? AND current_enrollment < max_capacity";
                try (PreparedStatement ps2 = conn.prepareStatement(openSql)) {
                    ps2.setInt(1, courseId);
                    ps2.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search courses by name or code
    public List<Course> searchCourses(String keyword) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE LOWER(course_name) LIKE ? OR LOWER(course_code) LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String k = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapCourse(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Delete course
    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Cannot delete course — students may be enrolled!");
        }
        return false;
    }

    // Helper to map ResultSet to Course object
    private Course mapCourse(ResultSet rs) throws SQLException {
        return new Course(
            rs.getInt("id"),
            rs.getString("course_code"),
            rs.getString("course_name"),
            rs.getString("instructor"),
            rs.getInt("credits"),
            rs.getInt("max_capacity"),
            rs.getInt("current_enrollment"),
            rs.getString("schedule"),
            rs.getString("semester"),
            rs.getString("status")
        );
    }
}
