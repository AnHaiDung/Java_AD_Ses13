package btth;

import btvn.Mid1.DBConnection;

import java.sql.*;
import java.util.Scanner;

public class DischargeManagement {
    public void setupDatabase() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS patients (id INT PRIMARY KEY, name VARCHAR(100), status VARCHAR(50))");
            stmt.execute("CREATE TABLE IF NOT EXISTS beds (bed_id VARCHAR(10) PRIMARY KEY, patient_id INT, status VARCHAR(50))");
            stmt.execute("CREATE TABLE IF NOT EXISTS invoices (invoice_id INT AUTO_INCREMENT PRIMARY KEY, patient_id INT, amount DOUBLE, create_date DATETIME)");

            ResultSet rs = stmt.executeQuery("SELECT id FROM patients WHERE id = 101");
            if (!rs.next()) {
                stmt.execute("INSERT INTO patients VALUES (101, 'Nguyễn Văn A', 'Đang điều trị')");
                stmt.execute("INSERT INTO beds VALUES ('G01', 101, 'Đang sử dụng')");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dischargeProcess(int patientId, double amount) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement("INSERT INTO invoices (patient_id, amount, create_date) VALUES (?, ?, NOW())")) {
                ps1.setInt(1, patientId);
                ps1.setDouble(2, amount);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement("UPDATE patients SET status = 'Đã xuất viện' WHERE id = ?")) {
                ps2.setInt(1, patientId);
                ps2.executeUpdate();
            }

            try (PreparedStatement ps3 = conn.prepareStatement("UPDATE beds SET status = 'Trống', patient_id = NULL WHERE patient_id = ?")) {
                ps3.setInt(1, patientId);
                ps3.executeUpdate();
            }

            conn.commit();
            System.out.println(">>> SUCCESS");

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
            System.err.println(">>> FAILED: " + e.getMessage());
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public static void main(String[] args) {
        DischargeManagement manager = new DischargeManagement();
        manager.setupDatabase();
        manager.dischargeProcess(101, 1200000.0);
    }
}
