package config;

import java.sql.*;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class config {
    private static final String DB_URL = "jdbc:sqlite:gymdb.db";

    // ==========================
    // DATABASE CONNECTION
    // ==========================
    public static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
            return null;
        }
    }

    // ==========================
    // ADD RECORD
    // ==========================
    public void addRecord(String sql, Object... values) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ps.executeUpdate();
            System.out.println("✅ Record added successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Failed to add record: " + e.getMessage());
        }
    }

    // ==========================
    // UPDATE RECORD
    // ==========================
    public void updateRecord(String sql, Object... values) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("✅ Record updated!");
            else System.out.println("⚠️ No record found.");
        } catch (SQLException e) {
            System.out.println("❌ Failed to update: " + e.getMessage());
        }
    }

    // ==========================
    // DELETE RECORD
    // ==========================
    public void deleteRecord(String sql, Object... values) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("🗑️ Record deleted!");
            else System.out.println("⚠️ No record found.");
        } catch (SQLException e) {
            System.out.println("❌ Failed to delete: " + e.getMessage());
        }
    }

    // ==========================
    // FETCH RECORDS (LIST)
    // ==========================
    public List<Map<String, Object>> fetchRecords(String sql, Object... values) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= cols; i++) {
                    row.put(md.getColumnName(i), rs.getObject(i));
                }
                list.add(row);
            }
        } catch (SQLException e) {
            System.out.println("❌ Fetch error: " + e.getMessage());
        }
        return list;
    }

    // ==========================
    // VIEW RECORDS (TABLE FORMAT)
    // ==========================
    public void viewRecords(String sql, String[] headers, String[] columns) {
        List<Map<String, Object>> rows = fetchRecords(sql);
        if (rows.isEmpty()) {
            System.out.println("⚠️ No records found.");
            return;
        }

        System.out.println("\n" + String.join(" | ", headers));
        System.out.println("-".repeat(60));

        for (Map<String, Object> row : rows) {
            for (String col : columns) {
                System.out.print(row.get(col) + " | ");
            }
            System.out.println();
        }
    }

    // ==========================
    // PASSWORD HASHING (SHA-256)
    // ==========================
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            System.out.println("❌ Error hashing password: " + e.getMessage());
            return null;
        }
    }
}
