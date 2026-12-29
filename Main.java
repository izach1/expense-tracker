import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        double total = 0;
        double foodThisMonth = 0;

        LocalDate today = LocalDate.now();
        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("M/d/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        boolean adding = true;
        createTable();
        ArrayList<Expense> expenses = loadExpenses();

        while (adding) {
            Expense d = new Expense();
            boolean valid = false;
            boolean validDate = false;
            while (!valid) {
                System.out.print("Enter amount for purchase: ");
                try {
                    d.amount = Double.parseDouble(scanner.nextLine());
                    if (d.amount <= 0) {
                        System.out.println("Amount must be positive and not 0");
                    } else {
                        valid = true;
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Thats not a number, try again.");
                }
            }
            d.purchase = readText(scanner, "Enter purchase name: ");
            d.category = readText(scanner, "Enter category: ").toLowerCase();
            while (!validDate) {
                System.out.print("Enter date (mm/dd/yyyy): ");
                try {
                    d.date = LocalDate.parse(scanner.nextLine(), format);
                    validDate = true;
                } catch (DateTimeParseException ex) {
                    System.out.println("Invalid date, try again.");
                }
            }

            expenses.add(d);
            saveExpenses(expenses);
            addToDatabase(d);

            System.out.print("Do you want to add another expense? (yes/no): ");
            adding = scanner.nextLine().equalsIgnoreCase("yes");
        }

        for (Expense expense : expenses) {
            System.out.println("The " + expense.purchase + " cost " + expense.amount);
            total += expense.amount;

            if (expense.category.equals("food") && expense.date.getMonthValue() == today.getMonthValue()
                    && expense.date.getYear() == today.getYear()) {
                foodThisMonth += expense.amount;
            }
        }

        System.out.println("The total is " + total);
        System.out.println("Total cost for food this month: " + foodThisMonth);
        printCategoryTotals(expenses);
    }

    static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine();
            if (text.contains(",")) {
                System.out.println("No commas please, try again.");
            } else {
                return text;
            }
        }
    }

    static void saveExpenses(ArrayList<Expense> expenses) {
        try (PrintWriter writer = new PrintWriter("expenses.csv")) {
            for (Expense expense : expenses) {
                writer.println(expense.amount + "," + expense.purchase + ","
                        + expense.category + "," + expense.date);
            }
        } catch (IOException ex) {
            System.out.println("Couldn't save: " + ex.getMessage());
        }
    }

    static void addToDatabase(Expense e) {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
                PreparedStatement insert = db.prepareStatement("INSERT INTO expenses VALUES(?,?,?,?)")) {
            insert.setDouble(1, e.amount);
            insert.setString(2, e.purchase);
            insert.setString(3, e.category);
            insert.setString(4, e.date.toString());
            insert.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("DB error: " + ex.getMessage());
        }
    }

    static ArrayList<Expense> loadExpenses() {
        ArrayList<Expense> expenses = new ArrayList<>();

        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
                Statement stmt = db.createStatement();
                ResultSet rows = stmt.executeQuery("SELECT * FROM expenses")) {
            while (rows.next()) {
                Expense e = new Expense();
                e.amount = rows.getDouble("amount");
                e.purchase = rows.getString("purchase");
                e.category = rows.getString("category");
                e.date = LocalDate.parse(rows.getString("date"));
                expenses.add(e);
            }
        } catch (SQLException ex) {
            System.out.println("Couldn't load: " + ex.getMessage());
            System.exit(1); // stop, so we never carry on with missing data
        }
        return expenses;
    }
        static void createTable() {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
                Statement stmt = db.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS expenses (amount REAL, purchase TEXT, category TEXT, date TEXT)");
        } catch (SQLException ex) {
            System.out.println("Couldn't set up the database: " + ex.getMessage());
            System.exit(1);
        }
    }

    static void printCategoryTotals(ArrayList<Expense> expenses) {
        HashMap<String, Double> counts = new HashMap<>();

        for (Expense e : expenses) {
            double soFar = counts.getOrDefault(e.category, 0.0);
            counts.put(e.category, soFar + e.amount);
        }

        for (String category : counts.keySet()) {
            System.out.println(category + ": " + counts.get(category));
        }
    }
}

class Expense {
    double amount;
    String purchase;
    String category;
    LocalDate date;
}