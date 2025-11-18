package main;

import config.config;
import java.util.*;
import java.time.LocalDate;

public class main {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            config db = new config();
            System.out.println("=== GYM MANAGEMENT SYSTEM ===");

            int choice;
            do {
                System.out.println("\n1. Register");
                System.out.println("2. Login");
                System.out.println("0. Exit");
                System.out.print("Choose option: ");
                choice = safeIntInput(sc);

                switch (choice) {
                    case 1 -> register(sc, db);
                    case 2 -> {
                        if (login(sc, db)) {
                            mainMenu(sc, db);
                        }
                    }
                    case 0 -> System.out.println("👋 Goodbye!");
                    default -> System.out.println("❌ Invalid option!");
                }
            } while (choice != 0);
        }
    }

    // ==========================
    // REGISTER
    // ==========================
    private static void register(Scanner sc, config db) {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();

        String email;
        while (true) {
            System.out.print("Email: ");
            email = sc.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("⚠️ Email cannot be empty.");
                continue;
            }
            String check = "SELECT * FROM users WHERE email = ?";
            if (db.fetchRecords(check, email).isEmpty()) break;
            System.out.println("⚠️ Email already registered. Try a different one.");
        }

        System.out.print("Password: ");
        String pass = sc.nextLine().trim();
        String hashed = config.hashPassword(pass);

        System.out.print("User Type (admin/staff) [default staff]: ");
        String userType = sc.nextLine().trim();
        if (userType.isEmpty()) userType = "staff";

        String sql = "INSERT INTO users(name, email, password, user_type, status) VALUES(?,?,?,?,?)";
        db.addRecord(sql, name, email, hashed, userType, "active");

        System.out.println("✅ Registration successful!");
    }

    // ==========================
    // LOGIN
    // ==========================
    private static boolean login(Scanner sc, config db) {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Password: ");
        String pass = sc.nextLine().trim();
        String hashed = config.hashPassword(pass);

        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND status = 'active'";
        List<Map<String, Object>> res = db.fetchRecords(sql, email, hashed);

        if (res.isEmpty()) {
            System.out.println("❌ Invalid credentials or inactive account.");
            return false;
        } else {
            Map<String, Object> user = res.get(0);
            System.out.println("✅ Welcome, " + user.get("name") + " (" + user.get("user_type") + ")");
            return true;
        }
    }

    // ==========================
    // MAIN MENU
    // ==========================
    private static void mainMenu(Scanner sc, config db) {
        int ch;
        do {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Manage Members");
            System.out.println("2. Manage Memberships");
            System.out.println("3. Manage Trainers");
            System.out.println("4. Manage Payments");
            System.out.println("5. View Users");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            ch = safeIntInput(sc);

            switch (ch) {
                case 1 -> manageMembers(sc, db);
                case 2 -> manageMemberships(sc, db);
                case 3 -> manageTrainers(sc, db);
                case 4 -> managePayments(sc, db);
                case 5 -> viewUsers(db);
                case 0 -> System.out.println("👋 Logged out.");
                default -> System.out.println("Invalid choice.");
            }
        } while (ch != 0);
    }

    // ==========================
    // MEMBERS CRUD
    // ==========================
    private static void manageMembers(Scanner sc, config db) {
        int opt;
        do {
            System.out.println("\n--- MEMBERS ---");
            System.out.println("1. Add Member");
            System.out.println("2. View Members");
            System.out.println("3. Update Member");
            System.out.println("4. Delete Member");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            opt = safeIntInput(sc);

            switch (opt) {
                case 1 -> {
                    System.out.print("Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Gender: ");
                    String gender = sc.nextLine().trim();
                    System.out.print("Age: ");
                    int age = safeIntInput(sc);
                    System.out.print("Contact: ");
                    String contact = sc.nextLine().trim();
                    System.out.print("Membership ID: ");
                    int mid = safeIntInput(sc);
                    String date = LocalDate.now().toString();

                    db.addRecord("INSERT INTO member(name, gender, age, contact, join_date, membership_id) VALUES(?,?,?,?,?,?)",
                            name, gender, age, contact, date, mid);
                }
                case 2 -> {
                    String[] h = {"ID", "Name", "Gender", "Age", "Contact", "Join Date", "Membership ID"};
                    String[] c = {"member_id", "name", "gender", "age", "contact", "join_date", "membership_id"};
                    db.viewRecords("SELECT * FROM member", h, c);
                }
                case 3 -> {
                    System.out.print("Member ID to update: ");
                    int id = safeIntInput(sc);
                    System.out.print("New Name: ");
                    String n = sc.nextLine();
                    System.out.print("New Gender: ");
                    String g = sc.nextLine();
                    System.out.print("New Age: ");
                    int a = safeIntInput(sc);
                    System.out.print("New Contact: ");
                    String ct = sc.nextLine();
                    System.out.print("New Membership ID: ");
                    int m = safeIntInput(sc);
                    db.updateRecord("UPDATE member SET name=?, gender=?, age=?, contact=?, membership_id=? WHERE member_id=?",
                            n, g, a, ct, m, id);
                }
                case 4 -> {
                    System.out.print("Member ID to delete: ");
                    int del = safeIntInput(sc);
                    db.deleteRecord("DELETE FROM member WHERE member_id=?", del);
                }
            }
        } while (opt != 0);
    }

    // ==========================
    // MEMBERSHIP CRUD
    // ==========================
    private static void manageMemberships(Scanner sc, config db) {
        int opt;
        do {
            System.out.println("\n--- MEMBERSHIPS ---");
            System.out.println("1. Add Membership Type");
            System.out.println("2. View Memberships");
            System.out.println("3. Update Membership");
            System.out.println("4. Delete Membership");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            opt = safeIntInput(sc);

            switch (opt) {
                case 1 -> {
                    System.out.print("Type: ");
                    String type = sc.nextLine();
                    System.out.print("Duration (months): ");
                    int dur = safeIntInput(sc);
                    System.out.print("Price: ");
                    double price = safeDoubleInput(sc);
                    db.addRecord("INSERT INTO membership(type, duration_months, price) VALUES(?,?,?)",
                            type, dur, price);
                }
                case 2 -> {
                    String[] h = {"ID", "Type", "Duration", "Price"};
                    String[] c = {"membership_id", "type", "duration_months", "price"};
                    db.viewRecords("SELECT * FROM membership", h, c);
                }
                case 3 -> {
                    System.out.print("Membership ID to update: ");
                    int id = safeIntInput(sc);
                    System.out.print("New Type: ");
                    String t = sc.nextLine();
                    System.out.print("New Duration: ");
                    int d = safeIntInput(sc);
                    System.out.print("New Price: ");
                    double p = safeDoubleInput(sc);
                    db.updateRecord("UPDATE membership SET type=?, duration_months=?, price=? WHERE membership_id=?",
                            t, d, p, id);
                }
                case 4 -> {
                    System.out.print("Membership ID to delete: ");
                    int del = safeIntInput(sc);
                    db.deleteRecord("DELETE FROM membership WHERE membership_id=?", del);
                }
            }
        } while (opt != 0);
    }

    // ==========================
    // TRAINERS CRUD
    // ==========================
    private static void manageTrainers(Scanner sc, config db) {
        int opt;
        do {
            System.out.println("\n--- TRAINERS ---");
            System.out.println("1. Add Trainer");
            System.out.println("2. View Trainers");
            System.out.println("3. Update Trainer");
            System.out.println("4. Delete Trainer");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            opt = safeIntInput(sc);

            switch (opt) {
                case 1 -> {
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Specialty: ");
                    String sp = sc.nextLine();
                    System.out.print("Contact: ");
                    String ct = sc.nextLine();
                    db.addRecord("INSERT INTO trainer(name, specialty, contact) VALUES(?,?,?)", name, sp, ct);
                }
                case 2 -> {
                    String[] h = {"ID", "Name", "Specialty", "Contact"};
                    String[] c = {"trainer_id", "name", "specialty", "contact"};
                    db.viewRecords("SELECT * FROM trainer", h, c);
                }
                case 3 -> {
                    System.out.print("Trainer ID to update: ");
                    int id = safeIntInput(sc);
                    System.out.print("New Name: ");
                    String n = sc.nextLine();
                    System.out.print("New Specialty: ");
                    String s = sc.nextLine();
                    System.out.print("New Contact: ");
                    String c = sc.nextLine();
                    db.updateRecord("UPDATE trainer SET name=?, specialty=?, contact=? WHERE trainer_id=?",
                            n, s, c, id);
                }
                case 4 -> {
                    System.out.print("Trainer ID to delete: ");
                    int del = safeIntInput(sc);
                    db.deleteRecord("DELETE FROM trainer WHERE trainer_id=?", del);
                }
            }
        } while (opt != 0);
    }

    // ==========================
    // PAYMENTS CRUD
    // ==========================
    private static void managePayments(Scanner sc, config db) {
        int opt;
        do {
            System.out.println("\n--- PAYMENTS ---");
            System.out.println("1. Add Payment");
            System.out.println("2. View Payments");
            System.out.println("3. Delete Payment");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            opt = safeIntInput(sc);

            switch (opt) {
                case 1 -> {
                    System.out.print("Member ID: ");
                    int mid = safeIntInput(sc);
                    System.out.print("Amount: ");
                    double amt = safeDoubleInput(sc);
                    String date = LocalDate.now().toString();
                    db.addRecord("INSERT INTO payment(member_id, amount, payment_date) VALUES(?,?,?)",
                            mid, amt, date);
                }
                case 2 -> {
                    String[] h = {"ID", "Member ID", "Amount", "Date"};
                    String[] c = {"payment_id", "member_id", "amount", "payment_date"};
                    db.viewRecords("SELECT * FROM payment", h, c);
                }
                case 3 -> {
                    System.out.print("Payment ID to delete: ");
                    int del = safeIntInput(sc);
                    db.deleteRecord("DELETE FROM payment WHERE payment_id=?", del);
                }
            }
        } while (opt != 0);
    }

    // ==========================
    // VIEW USERS
    // ==========================
    private static void viewUsers(config db) {
        String[] h = {"ID", "Name", "Email", "Type", "Status"};
        String[] c = {"user_id", "name", "email", "user_type", "status"};
        db.viewRecords("SELECT * FROM users", h, c);
    }

    // ==========================
    // SAFE INPUT HANDLERS
    // ==========================
    private static int safeIntInput(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static double safeDoubleInput(Scanner sc) {
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (Exception e) {
            return 0.0;
        }
    }
}
