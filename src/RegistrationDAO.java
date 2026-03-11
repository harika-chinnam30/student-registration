import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {

    private Connection conn = DBConnection.getConnection();
    private CourseDAO courseDAO = new CourseDAO();

    // Check if student already has an active registration (any course)
    public boolean hasActiveRegistration(int studentId) {
        String sql = "SELECT id FROM registrations WHERE student_id = ? AND status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Register student for a course
    public boolean registerCourse(int studentId, int courseId) {
        // Check if student already registered for any course
        if (hasActiveRegistration(studentId)) {
            System.out.println("❌ You are already registered for a course!");
            System.out.println("   Please drop your current course before registering for a new one.");
            return false;
        }

        // Check if already registered for this specific course before (even if dropped)
        if (isAlreadyRegistered(studentId, courseId)) {
            System.out.println("❌ You are already registered for this course!");
            return false;
        }

        // Check course availability
        Course course = courseDAO.getCourseById(courseId);
        if (course == null) {
            System.out.println("❌ Course not found!");
            return false;
        }
        if (!course.getStatus().equals("OPEN")) {
            System.out.println("❌ Course is not open for registration!");
            return false;
        }
        if (course.getAvailableSeats() <= 0) {
            System.out.println("❌ Course is full! No seats available.");
            return false;
        }

        // Insert registration
        String sql = "INSERT INTO registrations (student_id, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
            courseDAO.updateEnrollment(courseId, +1);
            System.out.println("✅ Successfully registered for: " + course.getCourseName());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Drop a course by course code
    public boolean dropCourseByCode(int studentId, String courseCode) {
        String getCourseIdSql = "SELECT id FROM courses WHERE LOWER(course_code) = LOWER(?)";
        int courseId = -1;
        try (PreparedStatement ps = conn.prepareStatement(getCourseIdSql)) {
            ps.setString(1, courseCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) courseId = rs.getInt("id");
            else { System.out.println("❌ Course not found: " + courseCode); return false; }
        } catch (SQLException e) { e.printStackTrace(); return false; }

        // Check student is REGISTERED (not completed/dropped) for this course
        String checkSql = "SELECT id FROM registrations WHERE student_id = ? AND course_id = ? AND status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            if (!ps.executeQuery().next()) {
                System.out.println("❌ You are not currently registered for: " + courseCode);
                System.out.println("   (Course may already be completed or dropped)");
                return false;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }

        // Do the drop
        String sql = "UPDATE registrations SET status = 'DROPPED' WHERE student_id = ? AND course_id = ? AND status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                courseDAO.updateEnrollment(courseId, -1);
                System.out.println("✅ Course " + courseCode + " dropped successfully!");
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Drop a course
    public boolean dropCourse(int studentId, int courseId) {
        if (!isAlreadyRegistered(studentId, courseId)) {
            System.out.println("❌ You are not registered for this course!");
            return false;
        }

        String sql = "UPDATE registrations SET status = 'DROPPED' WHERE student_id = ? AND course_id = ? AND status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                courseDAO.updateEnrollment(courseId, -1);
                System.out.println("✅ Course dropped successfully!");
                return true;
            } else {
                System.out.println("❌ Course already dropped!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check if student is already registered
    public boolean isAlreadyRegistered(int studentId, int courseId) {
        String sql = "SELECT id FROM registrations WHERE student_id = ? AND course_id = ? AND status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get all registered courses for a student (only ACTIVE ones)
    public List<String> getStudentCourses(int studentId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT c.course_code, c.course_name, c.instructor, c.schedule, r.status, r.grade " +
                     "FROM registrations r JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? AND r.status = 'REGISTERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String entry = "  [" + rs.getString("course_code") + "] " +
                               rs.getString("course_name") +
                               " | " + rs.getString("instructor") +
                               " | " + rs.getString("schedule") +
                               " | Status: " + rs.getString("status") +
                               (rs.getString("grade") != null ? " | Grade: " + rs.getString("grade") : "");
                list.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get all registrations (Admin view)
    public void printAllRegistrations() {
        String sql = "SELECT s.student_id, s.name, c.course_code, c.course_name, r.status, r.registration_date, r.grade " +
                     "FROM registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "ORDER BY r.registration_date DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n📋 ALL REGISTRATIONS:");
            System.out.println("─".repeat(80));
            System.out.printf("%-12s %-20s %-10s %-25s %-12s %s%n",
                "StudentID", "Name", "Code", "Course", "Status", "Grade");
            System.out.println("─".repeat(80));
            while (rs.next()) {
                System.out.printf("%-12s %-20s %-10s %-25s %-12s %s%n",
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("status"),
                    rs.getString("grade") != null ? rs.getString("grade") : "-"
                );
            }
            System.out.println("─".repeat(80));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Print student grades
    public void printStudentGrades(int studentId) {
        String sql = "SELECT c.course_code, c.course_name, r.grade, r.status " +
                     "FROM registrations r JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? AND r.grade IS NOT NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            System.out.printf("%-10s %-28s %-8s %-12s%n", "Code", "Course Name", "Grade", "Status");
            System.out.println("─".repeat(60));
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10s %-28s %-8s %-12s%n",
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("grade"),
                    rs.getString("status"));
            }
            if (!found) System.out.println("  ℹ️  No grades assigned yet.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Print full registration history for a student
    public void printRegistrationHistory(int studentId) {
        String sql = "SELECT c.course_code, c.course_name, r.status, r.registration_date, r.grade " +
                     "FROM registrations r JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? ORDER BY r.registration_date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            System.out.printf("%-10s %-25s %-12s %-20s %-6s%n",
                "Code", "Course", "Status", "Date", "Grade");
            System.out.println("─".repeat(70));
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10s %-25s %-12s %-20s %-6s%n",
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("status"),
                    rs.getTimestamp("registration_date").toString().substring(0, 16),
                    rs.getString("grade") != null ? rs.getString("grade") : "-");
            }
            if (!found) System.out.println("  ℹ️  No registration history found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Assign grade (Admin) - using Student ID string and Course Code
    public boolean assignGradeByCode(String studentId, String courseCode, String grade) {
        String sql = "UPDATE registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "SET r.grade = ?, r.status = 'COMPLETED' " +
                     "WHERE LOWER(s.student_id) = LOWER(?) AND LOWER(c.course_code) = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, grade);
            ps.setString(2, studentId);
            ps.setString(3, courseCode);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Grade " + grade + " assigned to Student " + studentId + " for course " + courseCode);
                return true;
            } else {
                System.out.println("❌ No registration found for Student ID: " + studentId + " and Course: " + courseCode);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}