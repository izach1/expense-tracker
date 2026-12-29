import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

public class ImportCSV {
    public static void main(String[] args) {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
                Statement stmt = db.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS expenses(amount REAL, purchase TEXT, category TEXT, date TEXT)");

            Path file = Path.of("expenses.csv");
            try (PreparedStatement insert = db.prepareStatement("INSERT INTO expenses VALUES(?,?,?,?)")) {
                for (String line : Files.readAllLines(file)) {
                    String[] parts = line.split(",");
                    insert.setDouble(1, Double.parseDouble(parts[0]));
                    insert.setString(2, parts[1]);
                    insert.setString(3, parts[2]);
                    insert.setString(4, parts[3]);
                    insert.executeUpdate();
                }
            }
            try (ResultSet rows = stmt.executeQuery("SELECT COUNT(*) AS how_many, SUM(amount) AS total FROM expenses")) {
                rows.next();
                System.out.println("Expenses: " + rows.getInt("how_many"));
                System.out.println("Total: " + rows.getDouble("total"));
            }
        } catch (SQLException | IOException ex) {
            System.out.println("Import problem: " + ex.getMessage());
        }
    }
}
