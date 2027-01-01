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
        Scanner scanner = new Scanner(System.in);
        createTable();
        ArrayList<Expense> expenses = loadExpenses();

        boolean menuChoice = true;

        while (menuChoice) {
            System.out.println("1. Add");
            System.out.println("2. View");
            System.out.println("3. Delete");
            System.out.println("4. Exit");
            System.out.print("Enter a choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> {
                    addExpense(expenses, scanner); 
                    expenses = loadExpenses(); }
                case "2" -> viewExpenses(expenses);
                case "3" -> {
                    viewExpenses(expenses);
                    deleteExpense(scanner);
                    expenses = loadExpenses();
                    saveExpenses(expenses);
                }
                case "4" -> {
                    System.out.println("Exit");
                    menuChoice = false; }
                default -> System.out.println("Invalid choice");
            }
        }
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
                ResultSet rows = stmt.executeQuery("SELECT rowid, * FROM expenses")) {
            while (rows.next()) {
                Expense e = new Expense();
                e.id = rows.getInt("rowid");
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

    static void viewExpenses(ArrayList<Expense> expenses) {
        LocalDate today = LocalDate.now();
        double total = 0.0;
        double foodThisMonth = 0.0;

        for (Expense e : expenses) {
            System.out.println(e.id + ": The " + e.purchase + " cost " + e.amount);
            total += e.amount;

            if (e.category.equals("food")
                    && e.date.getMonthValue() == today.getMonthValue()
                    && e.date.getYear() == today.getYear()) {
                foodThisMonth += e.amount;
            }
        }
        System.out.println("The total is " + total);
        System.out.println("Food this month: " + foodThisMonth);
        printCategoryTotals(expenses);
    }

    static void addExpense(ArrayList<Expense> expenses, Scanner scanner) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("M/d/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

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
    }

    static void deleteExpense(Scanner scanner) {
        System.out.print("Enter the id to delete: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            deleteFromDatabase(id);
        } catch (NumberFormatException ex) {
            System.out.println("Thats not a number");
        }
    }

    static void deleteFromDatabase(int id) {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
                PreparedStatement delete = db.prepareStatement("DELETE FROM expenses WHERE rowid = ?")) 
                {
                delete.setInt(1, id);
                int deleted = delete.executeUpdate();
                if (deleted == 0)
                    System.out.println("No expense found with that id");
                else {
                    System.out.println("Deleted successfully");
                }
            } catch (SQLException ex) {
                System.out.println("Error deleting: " + ex.getMessage());
            }
    }
}

class Expense {
    double amount;
    String purchase;
    String category;
    LocalDate date;
    int id;
}