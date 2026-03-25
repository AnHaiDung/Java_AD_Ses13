package btvn.Mid2;

import btvn.Mid1.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class HospitalService {
    /**
     * PHẦN 1 - PHÂN TÍCH:
     * Việc chỉ in ra lỗi bằng System.out.println() trong khối catch là sai lầm nghiêm trọng vì:
     * 1. Nó vi phạm tính Atomicity: Tiền đã bị trừ ở Thao tác 1 nhưng hóa đơn chưa cập nhật ở Thao tác 2.
     * 2. Hệ thống không có hành động khôi phục (Rollback), dẫn đến dữ liệu bị mất cân bằng.
     * Hành động thiết yếu bị bỏ quên: conn.rollback() để hủy bỏ thao tác 1 nếu thao tác 2 thất bại.
     */
    public void payHospitalFee(int patientId, int invoiceId, double amount) {
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlDeductWallet = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            ps1 = conn.prepareStatement(sqlDeductWallet);
            ps1.setDouble(1, amount);
            ps1.setInt(2, patientId);
            ps1.executeUpdate();

            String sqlUpdateInvoice = "UPDATE Invoices SET status = 'PAID' WHERE invoice_id = ?";
            ps2 = conn.prepareStatement(sqlUpdateInvoice);
            ps2.setInt(1, invoiceId);
            ps2.executeUpdate();

            conn.commit();
            System.out.println("Thanh toán viện phí hoàn tất");

        } catch (Exception e) {


            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println(" Đã khôi phục dữ liệu về trạng thái an toàn ");
                } catch (SQLException se) {
                    se.printStackTrace();
                }
            }
        } finally {
            try {
                if (ps1 != null) ps1.close();
                if (ps2 != null) ps2.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
