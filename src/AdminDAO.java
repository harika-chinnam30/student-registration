import java.sql.*;

public class AdminDAO {

    private Connection conn = DBConnection.getConnection();

    // Register new admin
    public boolean registerAdmin(String adminId, String name, String email, String password) {
        // Check if any admin already exists with same email
        if (emailExists(email)) {
            System.out.println("❌ Email already registered!");
            return false;
        }
        if (adminIdExists(adminId)) {
            System.out.println("❌ Admin ID already exists!");
            return false;
        }
        String sql = "INSERT INTO admins (admin_id, name, email, password) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adminId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Admin login
    public Admin login(String email, String password) {
        String sql = "SELECT * FROM admins WHERE email = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Admin(
                    rs.getInt("id"),
                    rs.getString("admin_id"),
                    rs.getString("name"),
                    rs.getString("email")
                );
            } else {
                System.out.println("❌ Invalid email or password!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Delete admin account
    public boolean deleteAdmin(int id) {
        String sql = "DELETE FROM admins WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Cannot delete admin account!");
        }
        return false;
    }

    // Get admin password by ID (for verification)
    public String getPasswordById(int id) {
        String sql = "SELECT password FROM admins WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("password");
        } catch (SQLException e) { e.printStackTrace(); }
        return "";
    }

    // Change admin password
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        String checkSql = "SELECT id FROM admins WHERE id = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, id);
            ps.setString(2, oldPassword);
            if (!ps.executeQuery().next()) {
                System.out.println("❌ Old password is incorrect!");
                return false;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }

        String sql = "UPDATE admins SET password = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, id);
            ps.executeUpdate();
            System.out.println("✅ Password changed successfully!");
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Check if email exists
    private boolean emailExists(String email) {
        String sql = "SELECT id FROM admins WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check if admin ID exists
    private boolean adminIdExists(String adminId) {
        String sql = "SELECT id FROM admins WHERE admin_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adminId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}