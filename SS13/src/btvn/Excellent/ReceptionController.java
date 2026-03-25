package btvn.Excellent;

import java.sql.*;
import java.util.Scanner;

public class ReceptionController {
    public void processAdmission(String name, int age, int bedId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false);

            String sqlPatient = "INSERT INTO patients (name, age, bed_id) VALUES (?, ?, ?)";
            PreparedStatement ps1 = conn.prepareStatement(sqlPatient, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, name);
            ps1.setInt(2, age);
            ps1.setInt(3, bedId);
            ps1.executeUpdate();

            ResultSet rs = ps1.getGeneratedKeys();
            int patientId = 0;
            if (rs.next()) patientId = rs.getInt(1);

            String sqlBed = "UPDATE beds SET status = 'Occupied' WHERE id = ? AND status = 'Empty'";
            PreparedStatement ps2 = conn.prepareStatement(sqlBed);
            ps2.setInt(1, bedId);
            if (ps2.executeUpdate() == 0) throw new Exception("Giường đã có người hoặc không tồn tại!");

            String sqlFinance = "INSERT INTO finance (patient_id, amount, transaction_date) VALUES (?, ?, NOW())";
            PreparedStatement ps3 = conn.prepareStatement(sqlFinance);
            ps3.setInt(1, patientId);
            ps3.setDouble(2, amount);
            ps3.executeUpdate();

            conn.commit();
            System.out.println("Đã tiếp nhận bệnh nhân và xếp giường");

        } catch (Exception e) {
            System.err.println("LỖI : " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
                System.err.println("Đã hoàn tác .");
            } catch (SQLException se) { se.printStackTrace(); }
        }
    }
}
