import java.sql.*;

public class Library {

    static String url = "jdbc:mysql://localhost:3306/eg";
    static String user = "root";
    static String password = "1234";
    public static Connection con;

    static {
        try {
            con = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed: " + e.getMessage());
        }
    }
}
