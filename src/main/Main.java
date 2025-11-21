package main;

import config.dbConnect;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

   
    private static void createTablesIfNotExist(dbConnect con) {
        String usersTbl = "CREATE TABLE IF NOT EXISTS users (\n"
                + "  user_id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "  name TEXT,\n"
                + "  email TEXT UNIQUE,\n"
                + "  password TEXT,\n"
                + "  user_type TEXT,\n"
                + "  status TEXT\n"
                + ");";

        String memberTbl = "CREATE TABLE IF NOT EXISTS member (\n"
                + "  member_id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "  name TEXT,\n"
                + "  gender TEXT,\n"
                + "  age INTEGER,\n"
                + "  contact TEXT,\n"
                + "  join_date TEXT,\n"
                + "  membership_id INTEGER\n"
                + ");";

        String membershipTbl = "CREATE TABLE IF NOT EXISTS membership (\n"
                + "  membership_id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "  type TEXT,\n"
                + "  duration_months INTEGER,\n"
                + "  price REAL\n"
                + ");";

        String trainerTbl = "CREATE TABLE IF NOT EXISTS trainer (\n"
                + "  trainer_id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "  name TEXT,\n"
                + "  specialty TEXT,\n"
                + "  contact TEXT\n"
                + ");";

        String paymentTbl = "CREATE TABLE IF NOT EXISTS payment (\n"
                + "  payment_id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "  member_id INTEGER,\n"
                + "  amount REAL,\n"
                + "  payment_date TEXT\n"
                + ");";

        try (Connection conn = con.connectDB();
             Statement st = conn.createStatement()) {
            st.execute(usersTbl);
            st.execute(memberTbl);
            st.execute(membershipTbl);
            st.execute(trainerTbl);
            st.execute(paymentTbl);
        } catch (Exception e) {
            System.out.println("❌ Error creating tables: " + e.getMessage());
        }
    }

    // ======== Seed default admin ========
    private static void seedAdminIfNeeded(dbConnect con) {
        List<Map<String,Object>> admins = con.fetchRecords("SELECT * FROM users WHERE user_type='admin'");
        if(admins.isEmpty()) {
            String defaultEmail = "admin";
            String defaultPass = dbConnect.hashPassword("admin");
            con.addRecord("INSERT INTO users (name,email,password,user_type,status) VALUES (?,?,?,?,?)",
                    "Administrator", defaultEmail, defaultPass, "admin", "active");
            System.out.println("✅ Default admin created (email: admin / pass: admin)");
        }
    }

    
    public static void registerUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        if(!con.fetchRecords("SELECT * FROM users WHERE email=?", email).isEmpty()) {
            System.out.println("⚠️ Email already exists!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = dbConnect.hashPassword(sc.nextLine().trim());

        System.out.print("Enter User Type (staff/admin): ");
        String userType = sc.nextLine().trim().toLowerCase();
        if(!userType.equals("admin") && !userType.equals("staff")) userType = "staff";

        
        con.addRecord("INSERT INTO users (name,email,password,user_type,status) VALUES (?,?,?,?,?)",
                name,email,password,userType,"pending");
        System.out.println("✅ User registered! Waiting for admin approval.");
    }

    
    public static void loginUser(dbConnect con, Scanner sc) {
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = dbConnect.hashPassword(sc.nextLine().trim());

        List<Map<String,Object>> result = con.fetchRecords("SELECT * FROM users WHERE email=? AND password=?", email, password);

        if(result.isEmpty()) {
            System.out.println("❌ Invalid credentials!");
            return;
        }

        Map<String,Object> user = result.get(0);
        String status = user.get("status").toString();
        if(status.equalsIgnoreCase("pending")) {
            System.out.println("⏳ Your account is pending admin approval.");
            return;
        } else if(status.equalsIgnoreCase("inactive")) {
            System.out.println("❌ Your account is inactive.");
            return;
        }

        String userType = user.get("user_type").toString();
        String name = user.get("name").toString();

        System.out.println("✅ Welcome " + name);

        if(userType.equalsIgnoreCase("admin")) adminDashboard(con, sc);
        else staffDashboard(con, sc, name);
    }

   
    public static void adminDashboard(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. Manage Users");
            System.out.println("2. Manage Members");
            System.out.println("3. Manage Memberships");
            System.out.println("4. Manage Trainers");
            System.out.println("5. Manage Payments");
            System.out.println("6. Logout");
            System.out.print("Choice: ");
            choice = readInt(sc);

            switch(choice) {
                case 1: manageUsers(con, sc); break;
                case 2: manageMembers(con, sc); break;
                case 3: manageMemberships(con, sc); break;
                case 4: manageTrainers(con, sc); break;
                case 5: managePayments(con, sc); break;
                case 6: System.out.println("👋 Logging out..."); break;
                default: System.out.println("Invalid choice!"); break;
            }

        } while(choice != 6);
    }

    
    public static void staffDashboard(dbConnect con, Scanner sc, String name) {
        int choice;
        do {
            System.out.println("\n=== STAFF DASHBOARD ===");
            System.out.println("Welcome, " + name);
            System.out.println("1. View Members");
            System.out.println("2. Add Member");
            System.out.println("3. Update Member Contact");
            System.out.println("4. Search Member");
            System.out.println("5. Logout");
            System.out.print("Choice: ");
            choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM member",
                            new String[]{"ID","Name","Gender","Age","Contact","Join Date","Membership ID"},
                            new String[]{"member_id","name","gender","age","contact","join_date","membership_id"});
                    break;
                case 2:
                    System.out.print("Name: "); String n = sc.nextLine().trim();
                    System.out.print("Gender: "); String g = sc.nextLine().trim();
                    System.out.print("Age: "); int a = readInt(sc);
                    System.out.print("Contact: "); String c = sc.nextLine().trim();
                    String date = LocalDate.now().toString();
                    System.out.print("Membership ID: "); int mid = readInt(sc);
                    con.addRecord("INSERT INTO member (name,gender,age,contact,join_date,membership_id) VALUES (?,?,?,?,?,?)", n,g,a,c,date,mid);
                    break;
                case 3:
                    System.out.print("Member ID: "); int id = readInt(sc);
                    List<Map<String,Object>> check = con.fetchRecords("SELECT * FROM member WHERE member_id=?", id);
                    if(check.isEmpty()) System.out.println("❌ Member ID not found.");
                    else {
                        System.out.print("New Contact: "); String newC = sc.nextLine().trim();
                        con.updateRecord("UPDATE member SET contact=? WHERE member_id=?", newC, id);
                    }
                    break;
                case 4:
                    System.out.print("Enter Name to search: "); String s = "%" + sc.nextLine().trim() + "%";
                    List<Map<String,Object>> members = con.fetchRecords("SELECT * FROM member WHERE name LIKE ?", s);
                    if(members.isEmpty()) System.out.println("❌ No members found.");
                    else for(Map<String,Object> m: members)
                        System.out.println("• " + m.get("member_id")+" | "+m.get("name")+" | "+m.get("contact"));
                    break;
                case 5: System.out.println("👋 Logging out..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 5);
    }

    
    public static void manageUsers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE USERS ===");
            System.out.println("1. View Users");
            System.out.println("2. Approve Pending Users");
            System.out.println("3. Delete User");
            System.out.println("4. Back");
            System.out.print("Choice: "); choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM users",
                            new String[]{"ID","Name","Email","Type","Status"},
                            new String[]{"user_id","name","email","user_type","status"});
                    break;
                case 2:
                    List<Map<String,Object>> pending = con.fetchRecords("SELECT * FROM users WHERE status='pending'");
                    if(pending.isEmpty()) System.out.println("✅ No pending users.");
                    else {
                        for(Map<String,Object> u: pending)
                            System.out.println("• ID:"+u.get("user_id")+" | "+u.get("name")+" | "+u.get("email"));
                        System.out.print("Enter User ID to approve: "); int uid = readInt(sc);
                        List<Map<String,Object>> check = con.fetchRecords("SELECT * FROM users WHERE user_id=? AND status='pending'", uid);
                        if(check.isEmpty()) System.out.println("❌ User ID "+uid+" not found or already approved.");
                        else con.updateRecord("UPDATE users SET status='active' WHERE user_id=?", uid);
                    }
                    break;
                case 3:
                    System.out.print("User ID to delete: "); int id = readInt(sc);
                    List<Map<String,Object>> checkDel = con.fetchRecords("SELECT * FROM users WHERE user_id=?", id);
                    if(checkDel.isEmpty()) System.out.println("❌ User ID "+id+" does not exist.");
                    else con.deleteRecord("DELETE FROM users WHERE user_id=?", id);
                    break;
                case 4: System.out.println("Returning..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 4);
    }

   
    public static void manageMembers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE MEMBERS ===");
            System.out.println("1. View Members");
            System.out.println("2. Add Member");
            System.out.println("3. Update Member Contact");
            System.out.println("4. Delete Member");
            System.out.println("5. Search Member");
            System.out.println("6. Back");
            System.out.print("Choice: "); choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM member",
                            new String[]{"ID","Name","Gender","Age","Contact","Join Date","Membership ID"},
                            new String[]{"member_id","name","gender","age","contact","join_date","membership_id"});
                    break;
                case 2:
                    System.out.print("Name: "); String n = sc.nextLine().trim();
                    System.out.print("Gender: "); String g = sc.nextLine().trim();
                    System.out.print("Age: "); int a = readInt(sc);
                    System.out.print("Contact: "); String c = sc.nextLine().trim();
                    String date = LocalDate.now().toString();
                    System.out.print("Membership ID: "); int mid = readInt(sc);
                    con.addRecord("INSERT INTO member (name,gender,age,contact,join_date,membership_id) VALUES (?,?,?,?,?,?)", n,g,a,c,date,mid);
                    break;
                case 3:
                    System.out.print("Member ID to update: "); int id = readInt(sc);
                    List<Map<String,Object>> check = con.fetchRecords("SELECT * FROM member WHERE member_id=?", id);
                    if(check.isEmpty()) System.out.println("❌ Member ID not found.");
                    else {
                        System.out.print("New Contact: "); String newC = sc.nextLine().trim();
                        con.updateRecord("UPDATE member SET contact=? WHERE member_id=?", newC, id);
                    }
                    break;
                case 4:
                    System.out.print("Member ID to delete: "); int did = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM member WHERE member_id=?", did).isEmpty())
                        System.out.println("❌ Member ID not found.");
                    else con.deleteRecord("DELETE FROM member WHERE member_id=?", did);
                    break;
                case 5:
                    System.out.print("Enter Name to search: "); String s = "%" + sc.nextLine().trim() + "%";
                    List<Map<String,Object>> members = con.fetchRecords("SELECT * FROM member WHERE name LIKE ?", s);
                    if(members.isEmpty()) System.out.println("❌ No members found.");
                    else for(Map<String,Object> m: members)
                        System.out.println("• "+m.get("member_id")+" | "+m.get("name")+" | "+m.get("contact"));
                    break;
                case 6: System.out.println("Returning..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 6);
    }

    // ======== Manage Memberships ========
    public static void manageMemberships(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE MEMBERSHIPS ===");
            System.out.println("1. View Memberships");
            System.out.println("2. Add Membership");
            System.out.println("3. Update Price");
            System.out.println("4. Delete Membership");
            System.out.println("5. Search Membership");
            System.out.println("6. Back");
            System.out.print("Choice: "); choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM membership",
                            new String[]{"ID","Type","Duration","Price"},
                            new String[]{"membership_id","type","duration_months","price"});
                    break;
                case 2:
                    System.out.print("Type: "); String type = sc.nextLine().trim();
                    System.out.print("Duration: "); int dur = readInt(sc);
                    System.out.print("Price: "); double price = readDouble(sc);
                    con.addRecord("INSERT INTO membership (type,duration_months,price) VALUES (?,?,?)", type,dur,price);
                    break;
                case 3:
                    System.out.print("Membership ID to update: "); int id = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM membership WHERE membership_id=?", id).isEmpty())
                        System.out.println("❌ Membership ID not found.");
                    else {
                        System.out.print("New Price: "); double newP = readDouble(sc);
                        con.updateRecord("UPDATE membership SET price=? WHERE membership_id=?", newP,id);
                    }
                    break;
                case 4:
                    System.out.print("Membership ID to delete: "); int did = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM membership WHERE membership_id=?", did).isEmpty())
                        System.out.println("❌ Membership ID not found.");
                    else con.deleteRecord("DELETE FROM membership WHERE membership_id=?", did);
                    break;
                case 5:
                    System.out.print("Enter Type to search: "); String s = "%" + sc.nextLine().trim() + "%";
                    List<Map<String,Object>> list = con.fetchRecords("SELECT * FROM membership WHERE type LIKE ?", s);
                    if(list.isEmpty()) System.out.println("❌ No matches found.");
                    else for(Map<String,Object> m: list)
                        System.out.println("• "+m.get("membership_id")+" | "+m.get("type")+" | "+m.get("price"));
                    break;
                case 6: System.out.println("Returning..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 6);
    }

    // ======== Manage Trainers ========
    public static void manageTrainers(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE TRAINERS ===");
            System.out.println("1. View Trainers");
            System.out.println("2. Add Trainer");
            System.out.println("3. Update Contact");
            System.out.println("4. Delete Trainer");
            System.out.println("5. Search Trainer");
            System.out.println("6. Back");
            System.out.print("Choice: "); choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM trainer",
                            new String[]{"ID","Name","Specialty","Contact"},
                            new String[]{"trainer_id","name","specialty","contact"});
                    break;
                case 2:
                    System.out.print("Name: "); String n = sc.nextLine().trim();
                    System.out.print("Specialty: "); String sp = sc.nextLine().trim();
                    System.out.print("Contact: "); String c = sc.nextLine().trim();
                    con.addRecord("INSERT INTO trainer (name,specialty,contact) VALUES (?,?,?)", n,sp,c);
                    break;
                case 3:
                    System.out.print("Trainer ID to update: "); int id = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM trainer WHERE trainer_id=?", id).isEmpty())
                        System.out.println("❌ Trainer ID not found.");
                    else {
                        System.out.print("New Contact: "); String newC = sc.nextLine().trim();
                        con.updateRecord("UPDATE trainer SET contact=? WHERE trainer_id=?", newC,id);
                    }
                    break;
                case 4:
                    System.out.print("Trainer ID to delete: "); int did = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM trainer WHERE trainer_id=?", did).isEmpty())
                        System.out.println("❌ Trainer ID not found.");
                    else con.deleteRecord("DELETE FROM trainer WHERE trainer_id=?", did);
                    break;
                case 5:
                    System.out.print("Enter Name to search: "); String s = "%" + sc.nextLine().trim() + "%";
                    List<Map<String,Object>> list = con.fetchRecords("SELECT * FROM trainer WHERE name LIKE ?", s);
                    if(list.isEmpty()) System.out.println("❌ No matches found.");
                    else for(Map<String,Object> m: list)
                        System.out.println("• "+m.get("trainer_id")+" | "+m.get("name")+" | "+m.get("specialty"));
                    break;
                case 6: System.out.println("Returning..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 6);
    }

    // ======== Manage Payments ========
    public static void managePayments(dbConnect con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== MANAGE PAYMENTS ===");
            System.out.println("1. View Payments");
            System.out.println("2. Add Payment");
            System.out.println("3. Delete Payment");
            System.out.println("4. Back");
            System.out.print("Choice: "); choice = readInt(sc);

            switch(choice) {
                case 1:
                    con.viewRecords("SELECT * FROM payment",
                            new String[]{"ID","Member ID","Amount","Payment Date"},
                            new String[]{"payment_id","member_id","amount","payment_date"});
                    break;
                case 2:
                    System.out.print("Member ID: "); int mid = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM member WHERE member_id=?", mid).isEmpty()) {
                        System.out.println("❌ Member ID does not exist.");
                        break;
                    }
                    System.out.print("Amount: "); double amt = readDouble(sc);
                    String date = LocalDate.now().toString();
                    con.addRecord("INSERT INTO payment (member_id,amount,payment_date) VALUES (?,?,?)", mid, amt, date);
                    break;
                case 3:
                    System.out.print("Payment ID to delete: "); int pid = readInt(sc);
                    if(con.fetchRecords("SELECT * FROM payment WHERE payment_id=?", pid).isEmpty())
                        System.out.println("❌ Payment ID not found.");
                    else con.deleteRecord("DELETE FROM payment WHERE payment_id=?", pid);
                    break;
                case 4: System.out.println("Returning..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 4);
    }

    // ======== Helpers ========
    private static int readInt(Scanner sc) {
        while(true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch(Exception e) {
                System.out.print("⚠️ Enter a valid number: ");
            }
        }
    }

    private static double readDouble(Scanner sc) {
        while(true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch(Exception e) {
                System.out.print("⚠️ Enter a valid number: ");
            }
        }
    }

    // ======== MAIN ========
    public static void main(String[] args) {
        dbConnect con = new dbConnect();
        createTablesIfNotExist(con);
        seedAdminIfNeeded(con);

        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\n=== GYM MANAGEMENT SYSTEM ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: "); choice = readInt(sc);

            switch(choice) {
                case 1: loginUser(con, sc); break;
                case 2: registerUser(con, sc); break;
                case 3: System.out.println("👋 Exiting..."); break;
                default: System.out.println("Invalid choice!"); break;
            }
        } while(choice != 3);

        sc.close();
    }
}
