import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DbTest {
    public static void main(String[] args) {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:test.db");
                Statement stmt = db.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS expenses(amount REAL, purchase TEXT, category TEXT, date TEXT)");

            try (PreparedStatement insert = db.prepareStatement("INSERT INTO expenses VALUES(?,?,?,?)")) {
                insert.setDouble(1, 10);
                insert.setString(2, "Mcdonalds");
                insert.setString(3, "food");
                insert.setString(4, "2026-12-01");
                insert.executeUpdate();
            }
            try (ResultSet rows = stmt.executeQuery("SELECT * FROM expenses")) {
                while (rows.next()) {
                    System.out.println(rows.getString("purchase") + ": " + rows.getDouble("amount"));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
        }
    }
}


