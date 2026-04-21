import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static ExpenseManager manager = new ExpenseManager();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    addExpense();
                    break;
                case 2:
                    viewExpenses();
                    break;
                case 3:
                    modifyExpense();
                    break;
                case 4:
                    deleteExpense();
                    break;
                case 5:
                    filterExpenses();
                    break;
                case 6:
                    manageCategories();
                    break;
                case 7:
                    reports();
                    break;
                case 0:
                    System.out.println("\nGoodbye! Keep tracking your expenses.");
                    running = false;
                    break;
                default:
                    System.out.println("\nInvalid choice. Try again.");
            }
        }
    }

    static void printBanner() {
        System.out.println("======================================");
        System.out.println("      PERSONAL EXPENSE TRACKER        ");
        System.out.println("       Core Java Internship Project   ");
        System.out.println("======================================");
    }

    static void printMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Modify Expense");
        System.out.println("4. Delete Expense");
        System.out.println("5. Filter Expenses");
        System.out.println("6. Manage Categories");
        System.out.println("7. Reports");
        System.out.println("0. Exit");
        System.out.println("================================");
    }

    static void addExpense() {
        System.out.println("\n--- Add New Expense ---");

        LocalDate date = readDate("Enter date (YYYY-MM-DD) [leave blank for today]: ", true);
        if (date == null) {
            date = LocalDate.now();
        }

        double amount = readPositiveDouble("Enter amount (Rs.): ");

        manager.listCategories();
        String category = readCategory();

        System.out.print("Enter description: ");
        String desc = sc.nextLine().trim();
        if (desc.isEmpty()) {
            desc = "N/A";
        }

        manager.addExpense(date, amount, category, desc);
    }

    static void viewExpenses() {
        System.out.println("\n--- All Expenses ---");
        manager.displayAll();
    }

    static void modifyExpense() {
        System.out.println("\n--- Modify Expense ---");
        manager.displayAll();

        int id = readInt("Enter Expense ID to modify (0 to cancel): ");
        if (id == 0) {
            return;
        }

        Expense existing = manager.findById(id);
        if (existing == null) {
            System.out.println("\nExpense ID not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep current value)");

        LocalDate date = readDate("New date [" + existing.getDate() + "]: ", true);
        if (date == null) {
            date = existing.getDate();
        }

        System.out.print("New amount [" + existing.getAmount() + "]: ");
        String amtInput = sc.nextLine().trim();
        double amount = existing.getAmount();
        if (!amtInput.isEmpty()) {
            try {
                amount = Double.parseDouble(amtInput);
                if (amount <= 0) {
                    System.out.println("Invalid amount. Keeping old amount.");
                    amount = existing.getAmount();
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Keeping old amount.");
                amount = existing.getAmount();
            }
        }

        manager.listCategories();
        System.out.print("New category [" + existing.getCategory() + "]: ");
        String catInput = sc.nextLine().trim();
        String category = catInput.isEmpty() ? existing.getCategory() : catInput;

        System.out.print("New description [" + existing.getDescription() + "]: ");
        String descInput = sc.nextLine().trim();
        String desc = descInput.isEmpty() ? existing.getDescription() : descInput;

        manager.modifyExpense(id, date, amount, category, desc);
    }

    static void deleteExpense() {
        System.out.println("\n--- Delete Expense ---");
        manager.displayAll();

        int id = readInt("Enter Expense ID to delete (0 to cancel): ");
        if (id == 0) {
            return;
        }

        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            if (!manager.deleteExpense(id)) {
                System.out.println("\nExpense ID not found.");
            }
        } else {
            System.out.println("\nDeletion cancelled.");
        }
    }

    static void filterExpenses() {
        System.out.println("\n--- Filter Expenses ---");
        System.out.println("(Press Enter to skip any filter)");

        LocalDate from = readDate("From date (YYYY-MM-DD): ", true);
        LocalDate to = readDate("To date (YYYY-MM-DD): ", true);

        manager.listCategories();
        System.out.print("Category filter (or Enter to skip): ");
        String cat = sc.nextLine().trim();
        String category = cat.isEmpty() ? null : cat;

        System.out.print("Minimum amount (or Enter to skip): ");
        String minStr = sc.nextLine().trim();
        Double minAmt = null;
        if (!minStr.isEmpty()) {
            try {
                minAmt = Double.parseDouble(minStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid minimum amount. Ignored.");
            }
        }

        System.out.print("Maximum amount (or Enter to skip): ");
        String maxStr = sc.nextLine().trim();
        Double maxAmt = null;
        if (!maxStr.isEmpty()) {
            try {
                maxAmt = Double.parseDouble(maxStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid maximum amount. Ignored.");
            }
        }

        System.out.println("\n--- Filtered Results ---");
        manager.displayFiltered(from, to, category, minAmt, maxAmt);
    }

    static void manageCategories() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Category Management ---");
            System.out.println("1. View Categories");
            System.out.println("2. Add Category");
            System.out.println("3. Delete Category");
            System.out.println("0. Back");

            int choice = readInt("Choice: ");

            switch (choice) {
                case 1:
                    manager.listCategories();
                    break;
                case 2:
                    System.out.print("New category name: ");
                    String name = sc.nextLine().trim();
                    if (!name.isEmpty()) {
                        manager.addCategory(name);
                    }
                    break;
                case 3:
                    manager.listCategories();
                    System.out.print("Category to delete: ");
                    String delName = sc.nextLine().trim();
                    if (!manager.deleteCategory(delName)) {
                        System.out.println("\nCategory not found.");
                    } else {
                        System.out.println("\nCategory deleted.");
                    }
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("\nInvalid choice.");
            }
        }
    }

    static void reports() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Monthly Expense Report");
            System.out.println("2. Category-wise Report");
            System.out.println("0. Back");

            int choice = readInt("Choice: ");

            switch (choice) {
                case 1:
                    int year = readInt("Enter year (e.g. 2024): ");
                    int month = readInt("Enter month (1-12): ");
                    if (month < 1 || month > 12) {
                        System.out.println("Invalid month.");
                    } else {
                        manager.monthlyReport(year, Month.of(month));
                    }
                    break;
                case 2:
                    manager.categoryReport();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("\nInvalid choice.");
            }
        }
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val > 0) {
                    return val;
                }
                System.out.println("Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    static LocalDate readDate(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            if (allowEmpty && input.isEmpty()) {
                return null;
            }

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use format YYYY-MM-DD.");
            }
        }
    }

    static String readCategory() {
        while (true) {
            System.out.print("Select category (name or number): ");
            String input = sc.nextLine().trim();

            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx >= 0 && idx < manager.getCategories().size()) {
                    return manager.getCategories().get(idx);
                }
            } catch (NumberFormatException e) {
                // ignore
            }

            for (String cat : manager.getCategories()) {
                if (cat.equalsIgnoreCase(input)) {
                    return cat;
                }
            }

            System.out.println("Invalid category. Try again.");
        }
    }
}

class Expense {
    private int id;
    private LocalDate date;
    private double amount;
    private String category;
    private String description;

    public Expense(int id, LocalDate date, double amount, String category, String description) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "ID: " + id +
               ", Date: " + date +
               ", Amount: Rs." + amount +
               ", Category: " + category +
               ", Description: " + description;
    }
}

class ExpenseManager {
    private List<Expense> expenses;
    private List<String> categories;
    private int nextId;

    public ExpenseManager() {
        expenses = new ArrayList<>();
        categories = new ArrayList<>();
        nextId = 1;

        categories.add("Food");
        categories.add("Travel");
        categories.add("Shopping");
        categories.add("Bills");
        categories.add("Health");
        categories.add("Other");
    }

    public List<String> getCategories() {
        return categories;
    }

    public void addExpense(LocalDate date, double amount, String category, String desc) {
        Expense expense = new Expense(nextId++, date, amount, category, desc);
        expenses.add(expense);
        System.out.println("Expense added successfully.");
    }

    public void displayAll() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        for (Expense e : expenses) {
            System.out.println(e);
        }
    }

    public Expense findById(int id) {
        for (Expense e : expenses) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    public void modifyExpense(int id, LocalDate date, double amount, String category, String desc) {
        Expense e = findById(id);
        if (e == null) {
            System.out.println("Expense ID not found.");
            return;
        }

        e.setDate(date);
        e.setAmount(amount);
        e.setCategory(category);
        e.setDescription(desc);
        System.out.println("Expense modified successfully.");
    }

    public boolean deleteExpense(int id) {
        Expense e = findById(id);
        if (e != null) {
            expenses.remove(e);
            System.out.println("Expense deleted successfully.");
            return true;
        }
        return false;
    }

    public void displayFiltered(LocalDate from, LocalDate to, String category, Double minAmt, Double maxAmt) {
        boolean found = false;

        for (Expense e : expenses) {
            boolean matches = true;

            if (from != null && e.getDate().isBefore(from)) {
                matches = false;
            }
            if (to != null && e.getDate().isAfter(to)) {
                matches = false;
            }
            if (category != null && !e.getCategory().equalsIgnoreCase(category)) {
                matches = false;
            }
            if (minAmt != null && e.getAmount() < minAmt) {
                matches = false;
            }
            if (maxAmt != null && e.getAmount() > maxAmt) {
                matches = false;
            }

            if (matches) {
                System.out.println(e);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching expenses found.");
        }
    }

    public void listCategories() {
        System.out.println("\nAvailable Categories:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + ". " + categories.get(i));
        }
    }

    public void addCategory(String name) {
        for (String cat : categories) {
            if (cat.equalsIgnoreCase(name)) {
                System.out.println("Category already exists.");
                return;
            }
        }
        categories.add(name);
        System.out.println("Category added successfully.");
    }

    public boolean deleteCategory(String name) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equalsIgnoreCase(name)) {
                categories.remove(i);
                return true;
            }
        }
        return false;
    }

    public void monthlyReport(int year, Month month) {
        double total = 0;

        System.out.println("\nMonthly Report for " + month + " " + year);

        for (Expense e : expenses) {
            if (e.getDate().getYear() == year && e.getDate().getMonth() == month) {
                System.out.println(e);
                total += e.getAmount();
            }
        }

        System.out.println("Total Expense: Rs." + total);
    }

    public void categoryReport() {
        Map<String, Double> map = new HashMap<>();

        for (Expense e : expenses) {
            map.put(e.getCategory(), map.getOrDefault(e.getCategory(), 0.0) + e.getAmount());
        }

        if (map.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        System.out.println("\nCategory-wise Report:");
        for (Map.Entry<String, Double> entry : map.entrySet()) {
            System.out.println(entry.getKey() + " : Rs." + entry.getValue());
        }
    }
}
