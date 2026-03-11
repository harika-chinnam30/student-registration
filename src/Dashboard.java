import java.sql.*;

public class Dashboard {

    private Connection conn = DBConnection.getConnection();

    public void showAdminDashboard() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║            📊 ADMIN DASHBOARD                ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.printf("  👨‍🎓 Total Students     : %d%n", count("students"));
        System.out.printf("  📚 Total Courses      : %d%n", count("courses"));
        System.out.printf("  📝 Total Registrations: %d%n", count("registrations"));
        System.out.printf("  ✅ Active Enrollments : %d%n", countWhere("registrations", "status = 'REGISTERED'"));
        System.out.printf("  🏁 Completed Courses  : %d%n", countWhere("registrations", "status = 'COMPLETED'"));
        System.out.printf("  🔓 Open Courses       : %d%n", countWhere("courses", "status = 'OPEN'"));
        System.out.printf("  🔒 Full Courses       : %d%n", countWhere("courses", "status = 'CLOSED'"));
        System.out.println("──────────────────────────────────────────────");
    }

    public void showStudentDashboard(int studentId, String name) {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║           📊 STUDENT DASHBOARD               ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.printf("  👋 Welcome, %s!%n", name);
        System.out.printf("  📚 Available Courses  : %d%n", countWhere("courses", "status = 'OPEN' AND current_enrollment < max_capacity"));
        System.out.printf("  📝 My Registrations   : %d%n", countWhereParam("registrations", "student_id = ?", studentId));
        System.out.printf("  ✅ Active Course      : %d%n", countWhereParam2("registrations", "student_id = ? AND status = 'REGISTERED'", studentId));
        System.out.printf("  🏁 Completed Courses  : %d%n", countWhereParam2("registrations", "student_id = ? AND status = 'COMPLETED'", studentId));
        System.out.println("──────────────────────────────────────────────");
    }

    private int count(String table) {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int countWhere(String table, String condition) {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table + " WHERE " + condition)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int countWhereParam(String table, String condition, int param) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + table + " WHERE " + condition)) {
            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int countWhereParam2(String table, String condition, int param) {
        return countWhereParam(table, condition, param);
    }
}
