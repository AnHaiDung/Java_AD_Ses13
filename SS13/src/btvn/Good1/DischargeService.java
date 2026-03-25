package btvn.Good1;

import btvn.Mid1.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DischargeService {
    /*
    BÁO CÁO
      1. ĐẦU VÀO (INPUT):
      - maBenhNhan (int), tienVienPhi (double).
      2. ĐẦU RA (OUTPUT):
      - Thành công: Cập nhật đồng bộ 3 bảng (Ví tiền, Giường, Trạng thái).
      - Thất bại: Rollback toàn bộ, ném ngoại lệ kèm lý do chi tiết.
      3. GIẢI PHÁP:
      - Sử dụng Transaction (conn.setAutoCommit(false)) để đảm bảo tính Atomicity.
      - Bẫy 1 (Thiếu tiền): Dùng SELECT kiểm tra số dư trước khi UPDATE.
      - Bẫy 2 (Dữ liệu ảo): Kiểm tra executeUpdate() == 0 để bắt lỗi sai ID.
     */
    public void dischargeAndSettlePayment(int patientId, double hospitalFee) {
        Connection conn = null;
        PreparedStatement psCheck = null;
        PreparedStatement psWallet = null;
        PreparedStatement psBed = null;
        PreparedStatement psPatient = null;

        try {
            conn = DBConnection.getConnection();

            conn.setAutoCommit(false);

            // BẪY 1: KIỂM TRA SỐ DƯ (TRƯỚC KHI THỰC HIỆN UPDATE)
            String sqlCheck = "SELECT balance FROM Patient_Wallet WHERE patient_id = ?";
            psCheck = conn.prepareStatement(sqlCheck);
            psCheck.setInt(1, patientId);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (balance < hospitalFee) {
                    throw new Exception("Lỗi: Số dư không đủ (" + balance + " < " + hospitalFee + ")");
                }
            } else {
                throw new Exception("Lỗi: Không tìm thấy ví tiền của bệnh nhân mã: " + patientId);
            }

            // BƯỚC 1: TRỪ TIỀN VIỆN PHÍ
            String sqlWallet = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            psWallet = conn.prepareStatement(sqlWallet);
            psWallet.setDouble(1, hospitalFee);
            psWallet.setInt(2, patientId);
            psWallet.executeUpdate();

            // BƯỚC 2: GIẢI PHÓNG GIƯỜNG BỆNH
            // BẪY 2: Kiểm tra Row Affected == 0 (Nếu bệnh nhân không có giường)
            String sqlBed = "UPDATE beds SET status = 'Empty' WHERE patient_id = ?";
            psBed = conn.prepareStatement(sqlBed);
            psBed.setInt(1, patientId);
            int rowsBed = psBed.executeUpdate();

            if (rowsBed == 0) {
                throw new Exception("Lỗi: Bệnh nhân chưa được gán giường hoặc mã bệnh nhân sai!");
            }

            // BƯỚC 3: CẬP NHẬT TRẠNG THÁI XUẤT VIỆN
            // BẪY 2: Kiểm tra Row Affected == 0 (Nếu mã bệnh nhân không tồn tại)
            String sqlPatient = "UPDATE patients SET status = 'Discharged' WHERE id = ?";
            psPatient = conn.prepareStatement(sqlPatient);
            psPatient.setInt(1, patientId);
            int rowsPatient = psPatient.executeUpdate();

            if (rowsPatient == 0) {
                throw new Exception("Lỗi: Cập nhật trạng thái thất bại. Mã bệnh nhân không tồn tại!");
            }

            conn.commit();
            System.out.println(">>> THÀNH CÔNG: Bệnh nhân " + patientId + " đã hoàn tất thủ tục xuất viện.");

        } catch (Exception e) {
            System.err.println(">>> THẤT BẠI: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println(">>> HỆ THỐNG: Đã Rollback dữ liệu (Tiền ví không bị trừ, giường không bị đổi).");
                } catch (SQLException se) {
                    se.printStackTrace();
                }
            }
        } finally {
            try {
                if (psCheck != null) psCheck.close();
                if (psWallet != null) psWallet.close();
                if (psBed != null) psBed.close();
                if (psPatient != null) psPatient.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
