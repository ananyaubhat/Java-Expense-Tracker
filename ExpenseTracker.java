import java.io.*;
import java.util.*;

class Expense {
    private String description;
    private double amount;
    private String date;
    
    public Expense(String description, double amount, String date) {
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return description + " - $" + amount + " (" + date + ")";
    }

    // Convert Expense to CSV format
    public String toCSV() {
        return description + " , " + amount + " , " + date;
    }

    // Parse CSV line to Expense object
    public static Expense fromCSV(String csvLine) {
        String[] parts = csvLine.split(" , ");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid CSV format");
        }
        return new Expense(parts[0], Double.parseDouble(parts[1]), parts[2]);
    }
}

public class ExpenseTracker {
    private String username;
    private String filename;
    private List<Expense> expenses;
    
    public ExpenseTracker(String username) {
        this.username = username;
        this.filename =  "Expenses_" + username +".csv";
        this.expenses = new ArrayList<>();
        loadExpenses();
    }

    public void addExpense(String description, double amount, String date) {
        expenses.add(new Expense(description, amount, date));
        System.out.println("Expense added successfully!");
    }

    public void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded.");
            return;
        }
        System.out.println("Expense List:");
        for (Expense expense : expenses) {
            System.out.println(expense);
        }
    }

    public void viewTotalExpense() {
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
        System.out.println("Total Expenses: $" + total);
    }

    public void saveExpenses() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) { // Overwrite mode
            writer.write("Description | Amount | Date\n"); // Always write header
    
            for (Expense expense : expenses) {
                writer.write(expense.toCSV());
                writer.newLine();
            }
            System.out.println("Expenses saved successfully to CSV file!");
        } catch (IOException e) {
            System.out.println("Error saving expenses: " + e.getMessage());
        }
    }
    
    public void loadExpenses() {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Hi! " + username);
            return;
        }
    
        expenses.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine();   // Read header and ignore
            System.out.println("Reading CSV file...");
    
            while ((line = reader.readLine()) != null) {
                try {
                    expenses.add(Expense.fromCSV(line));
                } catch (IllegalArgumentException e) {
                    System.out.println(line);
                }
            }
            System.out.println("Expenses loaded successfully from CSV file!");
        } catch (IOException e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter your name: ");
        String username = scanner.nextLine();
        ExpenseTracker tracker = new ExpenseTracker(username);

        while (true) {
            System.out.println("\nExpense Tracker Menu:");
            System.out.println("1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. View Total Expenses");
            System.out.println("4. Save Expenses");
            System.out.println("5. Load Expenses");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter description: ");
                    String desc = scanner.nextLine();
                    System.out.print("Enter amount: ");
                    double amount = scanner.nextDouble();
                    scanner.nextLine(); // Consume newline
                    System.out.print("Enter date (YYYY-MM-DD): ");
                    String date = scanner.nextLine();
                    tracker.addExpense(desc, amount, date);
                    break;
                case 2:
                    tracker.viewExpenses();
                    break;
                case 3:
                    tracker.viewTotalExpense();
                    break;
                case 4:
                    tracker.saveExpenses();
                    break;
                case 5:
                    tracker.loadExpenses();
                    break;
                case 6:
                    tracker.saveExpenses();
                    System.out.println("Exiting... Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
