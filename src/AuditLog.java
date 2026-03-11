import java.sql.*;

public class AuditLog {

    private Connection conn = DBConnection.getConnection();

    public AuditLog() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS audit_logs (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "user_type VARCHAR(20), " +
                     "user_id VARCHAR(50), " +
                     "action VARCHAR(200), " +
                     "log_time DATETIME DEFAULT CURRENT_TIMESTAMP)";
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void log(String userType, String userId, String action) {
        String sql = "INSERT INTO audit_logs (user_type, user_id, action) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userType);
            ps.setString(2, userId);
            ps.setString(3, action);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void printRecentLogs() {
        String sql = "SELECT * FROM audit_logs ORDER BY log_time DESC LIMIT 20";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n📋 RECENT ACTIVITY LOGS (Last 20):");
            System.out.println("─".repeat(80));
            System.out.printf("%-10s %-15s %-40s %-20s%n", "UserType", "UserID", "Action", "Time");
            System.out.println("─".repeat(80));
            while (rs.next()) {
                System.out.printf("%-10s %-15s %-40s %-20s%n",
                    rs.getString("user_type"),
                    rs.getString("user_id"),
                    rs.getString("action"),
                    rs.getTimestamp("log_time").toString().substring(0, 19));
            }
            System.out.println("─".repeat(80));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
