package btvn.Mid1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class Pharmacy {
    /*
      PHÂN TÍCH:
      Trong JDBC, mặc định Auto-Commit = true nên mỗi câu lệnh SQL sẽ được commit ngay sau khi thực thi thành công.
      Vì vậy, nếu câu lệnh trừ thuốc trong kho chạy xong thì dữ liệu đã được lưu lại ngay.
      Sau đó nếu câu lệnh lưu hồ sơ bệnh án bị lỗi do mạng chập chờn hoặc mất kết nối,
      thì JDBC không thể tự hủy câu lệnh UPDATE trước đó vì nó đã commit rồi.
      Kết quả là thuốc đã bị trừ nhưng không có bản ghi hồ sơ tương ứng, làm dữ liệu bị sai lệch.
      Muốn đảm bảo toàn vẹn dữ liệu thì phải tắt Auto-Commit và gom toàn bộ nghiệp vụ vào cùng một transaction.
     */
    public void dispenseMedicine(int medicineId, int quantity) {
        Connection conn = null;
        PreparedStatement psUpdate = null;
        PreparedStatement psInsert = null;

        try {
            conn = DBConnection.getConnection();

            conn.setAutoCommit(false);

            String sqlUpdate = "UPDATE medicines SET stock = stock - ? WHERE id = ?";
            psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, quantity);
            psUpdate.setInt(2, medicineId);
            psUpdate.executeUpdate();

            String sqlInsert = "INSERT INTO prescriptions (medicine_id, quantity_sold, sale_date) VALUES (?, ?, CURDATE())";
            psInsert = conn.prepareStatement(sqlInsert);
            psInsert.setInt(1, medicineId);
            psInsert.setInt(2, quantity);
            psInsert.executeUpdate();

            conn.commit();
            System.out.println("Đã cập nhật kho và lưu đơn thuốc.");

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
            System.err.println("Lỗi hệ thống: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (psUpdate != null) psUpdate.close();
                if (psInsert != null) psInsert.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
