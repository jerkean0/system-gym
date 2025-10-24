package Main;

import config.dbConnect;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    // ===== Helper Methods =====
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // ===== Registration (with duplicate email validation) =====
    public static void registerUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Email: ");
        String email = sc.next();

        // Duplicate email check
        while (true) {
            String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
            List<Map<String, Object>> result = con.fetchRecords(qry, email);

            if (result.isEmpty()) {
                break;
            } else {
                System.out.print("⚠️ Email already exists! Enter a different Email: ");
                email = sc.next();
            }
        }

        System.out.print("Enter Usertype (1-Admin / 2-Member): ");
        int typeChoice = sc.nextInt();
        String userType = (typeChoice == 1) ? "Admin" : "Member";

        System.out.print("Enter Password: ");
        String password = sc.next();
        String hashedPassword = hashPassword(password);

        String sql = "INSERT INTO tbl_user (u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, name, email, userType, "Pending", hashedPassword);
        System.out.println("✅ Registration successful! Please wait for Admin approval.");
    }

    // ===== Login (with usertype & status validation) =====
    public static void loginUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Email: ");
        String email = sc.next();
        System.out.print("Enter Password: ");
        String password = sc.next();
        String hashed = hashPassword(password);

        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
        List<Map<String, Object>> result = con.fetchRecords(qry, email, hashed);

        if (result.isEmpty()) {
            System.out.println("❌ Invalid credentials.");
            return;
        }

        Map<String, Object> user = result.get(0);
        String status = user.get("u_status").toString();
        String type = user.get("u_type").toString();

        if (status.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Account Pending Approval. Contact Admin.");
            return;
        }

        System.out.println("✅ Login Successful!");
        if (type.equalsIgnoreCase("Admin")) {
            adminDashboard(con, sc);
        } else {
            memberDashboard(user.get("u_name").toString());
        }
    }

    // ===== Admin Dashboard =====
    public static void adminDashboard(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. View All Users");
            System.out.println("2. Approve User");
            System.out.println("3. Delete User");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewUsers(con);
                    break;

                case 2:
                    viewUsers(con);
                    System.out.print("Enter User ID to Approve: ");
                    int id = sc.nextInt();
                    String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                    con.updateRecord(sql, "Approved", id);
                    System.out.println("✅ User Approved Successfully!");
                    break;

                case 3:
                    viewUsers(con);
                    System.out.print("Enter User ID to Delete: ");
                    int delId = sc.nextInt();
                    String delSql = "DELETE FROM tbl_user WHERE u_id = ?";
                    con.deleteRecord(delSql, delId);
                    System.out.println("🗑️ User Deleted Successfully!");
                    break;

                case 4:
                    System.out.println("👋 Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

    // ===== Member Dashboard =====
    public static void memberDashboard(String name) {
        System.out.println("\n=== MEMBER DASHBOARD ===");
        System.out.println("Welcome, " + name + "!");
        System.out.println("Enjoy your gym membership features here.");
    }

    // ===== View Users =====
    public static void viewUsers(dbConnect con) {
        String Query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        con.viewRecords(Query, headers, columns);
    }

    // ===== MAIN MENU =====
    public static void main(String[] args) {
        dbConnect con = new dbConnect();
        con.connectDB();
        Scanner sc = new Scanner(System.in);
        int choice;
        char cont;

        do {
            System.out.println("\n===== GYM MEMBERSHIP SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    loginUser(con, sc);
                    break;
                case 2:
                    registerUser(con, sc);
                    break;
                case 3:
                    System.out.println("👋 Exiting program...");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("✅ Thank you! Program ended.");
    }

    private static class var {

        public var() {
        }

        private Object get(String u_name) {
            throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
        }

        private var get(int i) {
            throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
        }

        private boolean isEmpty() {
            throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
        }
    }
}