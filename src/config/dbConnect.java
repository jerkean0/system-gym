package config;

import java.sql.*;
import java.util.*;

public class dbConnect {

    private static final String DB_URL = "jdbc:sqlite:gymdb.db";

    // ===== CONNECT TO DATABASE =====
    public Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(DB_URL);
            // System.out.println("✅ Database connected successfully!");
        } catch (Exception e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
        return con;
    }

    // ===== ADD RECORD =====
    public void addRecord(String sql, Object... values) {
        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setParameters(pstmt, values);
            pstmt.executeUpdate();
            System.out.println("✅ Record added successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Error adding record: " + e.getMessage());
        }
    }

    // ===== UPDATE RECORD =====
    public void updateRecord(String sql, Object... values) {
        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setParameters(pstmt, values);
            pstmt.executeUpdate();
            System.out.println("✅ Record updated successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Error updating record: " + e.getMessage());
        }
    }

    // ===== DELETE RECORD =====
    public void deleteRecord(String sql, Object... values) {
        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setParameters(pstmt, values);
            pstmt.executeUpdate();
            System.out.println("🗑️ Record deleted successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Error deleting record: " + e.getMessage());
        }
    }

    // ===== FETCH RECORDS =====
    public List<Map<String, Object>> fetchRecords(String sqlQuery, Object... values) {
        List<Map<String, Object>> records = new ArrayList<>();

        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {

            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }

            ResultSet rs = pstmt.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnName(i), rs.getObject(i));
                }
                records.add(row);
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching records: " + e.getMessage());
        }

        return records;
    }

    // ===== VIEW RECORDS (Pretty Print) =====
    public void viewRecords(String sql, String[] headers, String[] columns) {
        try (Connection conn = this.connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n------------------------------------------");
            for (String h : headers) {
                System.out.printf("%-20s", h);
            }
            System.out.println("\n------------------------------------------");

            while (rs.next()) {
                for (String c : columns) {
                    Object val = rs.getObject(c);
                    System.out.printf("%-20s", (val != null ? val.toString() : ""));
                }
                System.out.println();
            }

            System.out.println("------------------------------------------");
        } catch (SQLException e) {
            System.out.println("❌ Error viewing records: " + e.getMessage());
        }
    }

    // ===== PASSWORD HASHING (SHA-256) =====
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashedBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            System.out.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }

    // ===== HELPER: Set PreparedStatement Parameters =====
    private void setParameters(PreparedStatement pstmt, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            pstmt.setObject(i + 1, values[i]);
        }
    }
}