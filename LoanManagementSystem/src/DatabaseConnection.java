import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {
    static Connection con;

    public static Connection getConnection() {
        try {
            // Change username & password as per your MySQL setup
            String url = "jdbc:mysql://localhost:3306/loan_db";
            String user = "root";
            String password ="kavya07062007#123"; // Replace with your real MySQL password

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Database Connected Successfully!");
        } catch (Exception e) {
            System.out.println("❌ Database Connection Failed: " + e);
        }
        return con;
    }
}
