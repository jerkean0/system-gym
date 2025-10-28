package main;

import config.dbConnect;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    // ======== PASSWORD HASHING ========
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // ======== USER REGISTRATION ========
    public static void registerUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        // Check duplicate
        String checkQry = "SELECT * FROM users WHERE email = ?";
        List<Map<String, Object>> existing = con.fetchRecords(checkQry, email);
        if (!existing.isEmpty()) {
            System.out.println("⚠️ Email already exists!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = hashPassword(sc.nextLine());
        System.out.print("Enter User Type (admin/staff): ");
        String userType = sc.nextLine();

        String sql = "INSERT INTO users (name, email, password, user_type, status) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, name, email, password, userType, "active");
        System.out.println("✅ User Registered Successfully!");
    }

    // ======== USER LOGIN ========
    public static void loginUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = hashPassword(sc.nextLine());

        String qry = "SELECT * FROM users WHERE email = ? AND password = ?";
        List<Map<String, Object>> result = con.fetchRecords(qry, email, password);

        if (result.isEmpty()) {
            System.out.println("❌ Invalid credentials.");
            return;
        }

        Map<String, Object> user = result.get(0);
        String userType = user.get("user_type").toString();

        System.out.println("✅ Login Successful!");
        if (userType.equalsIgnoreCase("admin")) {
            adminDashboard(con, sc);
        } else {
            staffDashboard(con, sc, user.get("name").toString());
        }
    }

    // ======== ADMIN DASHBOARD ========
    public static void adminDashboard(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. Manage Users");
            System.out.println("2. Manage Members");
            System.out.println("3. Manage Memberships");
            System.out.println("4. Manage Trainers");
            System.out.println("5. Manage Payments");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    manageUsers(con, sc);
                    break;
                case 2:
                    manageMembers(con, sc);
                    break;
                case 3:
                    manageMemberships(con, sc);
                    break;
                case 4:
                    manageTrainers(con, sc);
                    break;
                case 5:
                    managePayments(con, sc);
                    break;
                case 6:
                    System.out.println("👋 Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 6);
    }

    // ======== STAFF DASHBOARD ========
    public static void staffDashboard(dbConnect con, Scanner sc, String name) {
        System.out.println("\nWelcome " + name + "! Limited staff access for now.");
    }

    // ======== MANAGE USERS ========
    public static void manageUsers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE USERS ===");
            System.out.println("1. View Users");
            System.out.println("2. Delete User");
            System.out.println("3. Back");
            System.out.print("Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    con.viewRecords("SELECT * FROM users",
                            new String[]{"ID", "Name", "Email", "Type", "Status"},
                            new String[]{"user_id", "name", "email", "user_type", "status"});
                    break;
                case 2:
                    System.out.print("Enter User ID to delete: ");
                    int id = Integer.parseInt(sc.nextLine());
                    con.deleteRecord("DELETE FROM users WHERE user_id = ?", id);
                    break;
                case 3:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 3);
    }

    // ======== MANAGE MEMBERS ========
    public static void manageMembers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE MEMBERS ===");
            System.out.println("1. View Members");
            System.out.println("2. Add Member");
            System.out.println("3. Update Member Contact");
            System.out.println("4. Delete Member");
            System.out.println("5. Search Member by Name");
            System.out.println("6. Back");
            System.out.print("Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    con.viewRecords("SELECT * FROM member",
                            new String[]{"ID", "Name", "Gender", "Age", "Contact", "Join Date", "Membership ID"},
                            new String[]{"member_id", "name", "gender", "age", "contact", "join_date", "membership_id"});
                    break;
                case 2:
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Gender: ");
                    String gender = sc.nextLine();
                    System.out.print("Age: ");
                    int age = Integer.parseInt(sc.nextLine());
                    System.out.print("Contact: ");
                    String contact = sc.nextLine();
                    String joinDate = LocalDate.now().toString();
                    System.out.print("Membership ID: ");
                    int mid = Integer.parseInt(sc.nextLine());
                    con.addRecord("INSERT INTO member (name, gender, age, contact, join_date, membership_id) VALUES (?, ?, ?, ?, ?, ?)",
                            name, gender, age, contact, joinDate, mid);
                    break;
                case 3:
                    System.out.print("Member ID to update: ");
                    int id3 = Integer.parseInt(sc.nextLine());
                    System.out.print("New Contact: ");
                    String newContact = sc.nextLine();
                    con.updateRecord("UPDATE member SET contact = ? WHERE member_id = ?", newContact, id3);
                    break;
                case 4:
                    System.out.print("Enter Member ID to delete: ");
                    int id4 = Integer.parseInt(sc.nextLine());
                    con.deleteRecord("DELETE FROM member WHERE member_id = ?", id4);
                    break;
                case 5:
                    System.out.print("Enter Member Name to search: ");
                    String search = "%" + sc.nextLine() + "%";
                    List<Map<String, Object>> members = con.fetchRecords("SELECT * FROM member WHERE name LIKE ?", search);
                    if (members.isEmpty()) System.out.println("❌ No members found.");
                    else
                        for (Map<String, Object> m : members)
                            System.out.println("• " + m.get("member_id") + " | " + m.get("name") + " | " + m.get("contact"));
                    break;
                case 6:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 6);
    }

    // ======== MANAGE MEMBERSHIPS ========
    public static void manageMemberships(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE MEMBERSHIPS ===");
            System.out.println("1. View Memberships");
            System.out.println("2. Add Membership");
            System.out.println("3. Update Price");
            System.out.println("4. Delete Membership");
            System.out.println("5. Search by Type");
            System.out.println("6. Back");
            System.out.print("Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    con.viewRecords("SELECT * FROM membership",
                            new String[]{"ID", "Type", "Duration", "Price"},
                            new String[]{"membership_id", "type", "duration_months", "price"});
                    break;
                case 2:
                    System.out.print("Type: ");
                    String type = sc.nextLine();
                    System.out.print("Duration (months): ");
                    int duration = Integer.parseInt(sc.nextLine());
                    System.out.print("Price: ");
                    double price = Double.parseDouble(sc.nextLine());
                    con.addRecord("INSERT INTO membership (type, duration_months, price) VALUES (?, ?, ?)", type, duration, price);
                    break;
                case 3:
                    System.out.print("Membership ID to update: ");
                    int id3 = Integer.parseInt(sc.nextLine());
                    System.out.print("New Price: ");
                    double newPrice = Double.parseDouble(sc.nextLine());
                    con.updateRecord("UPDATE membership SET price = ? WHERE membership_id = ?", newPrice, id3);
                    break;
                case 4:
                    System.out.print("Enter Membership ID to delete: ");
                    int id4 = Integer.parseInt(sc.nextLine());
                    con.deleteRecord("DELETE FROM membership WHERE membership_id = ?", id4);
                    break;
                case 5:
                    System.out.print("Enter Type keyword: ");
                    String tsearch = "%" + sc.nextLine() + "%";
                    List<Map<String, Object>> result = con.fetchRecords("SELECT * FROM membership WHERE type LIKE ?", tsearch);
                    if (result.isEmpty()) System.out.println("❌ No matches found.");
                    else
                        for (Map<String, Object> m : result)
                            System.out.println("• " + m.get("membership_id") + " | " + m.get("type") + " | ₱" + m.get("price"));
                    break;
                case 6:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 6);
    }

    // ======== MANAGE TRAINERS ========
    public static void manageTrainers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE TRAINERS ===");
            System.out.println("1. View Trainers");
            System.out.println("2. Add Trainer");
            System.out.println("3. Update Contact");
            System.out.println("4. Delete Trainer");
            System.out.println("5. Search by Name");
            System.out.println("6. Back");
            System.out.print("Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    con.viewRecords("SELECT * FROM trainer",
                            new String[]{"ID", "Name", "Specialty", "Contact"},
                            new String[]{"trainer_id", "name", "specialty", "contact"});
                    break;
                case 2:
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Specialty: ");
                    String spec = sc.nextLine();
                    System.out.print("Contact: ");
                    String contact = sc.nextLine();
                    con.addRecord("INSERT INTO trainer (name, specialty, contact) VALUES (?, ?, ?)", name, spec, contact);
                    break;
                case 3:
                    System.out.print("Trainer ID to update: ");
                    int id3 = Integer.parseInt(sc.nextLine());
                    System.out.print("New Contact: ");
                    String newContact = sc.nextLine();
                    con.updateRecord("UPDATE trainer SET contact = ? WHERE trainer_id = ?", newContact, id3);
                    break;
                case 4:
                    System.out.print("Enter Trainer ID to delete: ");
                    int id4 = Integer.parseInt(sc.nextLine());
                    con.deleteRecord("DELETE FROM trainer WHERE trainer_id = ?", id4);
                    break;
                case 5:
                    System.out.print("Enter Trainer Name keyword: ");
                    String search = "%" + sc.nextLine() + "%";
                    List<Map<String, Object>> result = con.fetchRecords("SELECT * FROM trainer WHERE name LIKE ?", search);
                    if (result.isEmpty()) System.out.println("❌ No trainers found.");
                    else
                        for (Map<String, Object> t : result)
                            System.out.println("• " + t.get("trainer_id") + " | " + t.get("name") + " | " + t.get("specialty"));
                    break;
                case 6:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 6);
    }

    // ======== MANAGE PAYMENTS ========
    public static void managePayments(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE PAYMENTS ===");
            System.out.println("1. View Payments");
            System.out.println("2. Add Payment");
            System.out.println("3. Delete Payment");
            System.out.println("4. Search Payments by Member ID");
            System.out.println("5. Back");
            System.out.print("Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    con.viewRecords("SELECT * FROM payment",
                            new String[]{"ID", "Member ID", "Amount", "Date"},
                            new String[]{"payment_id", "member_id", "amount", "payment_date"});
                    break;
                case 2:
                    System.out.print("Member ID: ");
                    int mid = Integer.parseInt(sc.nextLine());
                    System.out.print("Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());
                    String date = LocalDate.now().toString();
                    con.addRecord("INSERT INTO payment (member_id, amount, payment_date) VALUES (?, ?, ?)", mid, amt, date);
                    break;
                case 3:
                    System.out.print("Payment ID to delete: ");
                    int id3 = Integer.parseInt(sc.nextLine());
                    con.deleteRecord("DELETE FROM payment WHERE payment_id = ?", id3);
                    break;
                case 4:
                    System.out.print("Enter Member ID: ");
                    int memberId = Integer.parseInt(sc.nextLine());
                    List<Map<String, Object>> payments = con.fetchRecords("SELECT * FROM payment WHERE member_id = ?", memberId);
                    if (payments.isEmpty()) System.out.println("❌ No payments found for this member.");
                    else
                        for (Map<String, Object> p : payments)
                            System.out.println("• " + p.get("payment_id") + " | ₱" + p.get("amount") + " | " + p.get("payment_date"));
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 5);
    }

    // ======== MAIN MENU ========
    public static void main(String[] args) {
        dbConnect con = new dbConnect();
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\n===== GYM MANAGEMENT SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    loginUser(con, sc);
                    break;
                case 2:
                    registerUser(con, sc);
                    break;
                case 3:
                    System.out.println("👋 Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        } while (choice != 3);
    }
}
