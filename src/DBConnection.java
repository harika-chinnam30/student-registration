import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL      = "jdbc:mysql://localhost:3306/student_registration";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "ROOT"; // 👈 PUT YOUR MYSQL PASSWORD HERE

    private static Connection connection = null;

    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✅ Database connected!");
            } catch (ClassNotFoundException e) {
                System.out.println("❌ MySQL Driver not found!");
            } catch (SQLException e) {
                System.out.println("❌ Connection failed! Check your password.");
                e.printStackTrace();
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}