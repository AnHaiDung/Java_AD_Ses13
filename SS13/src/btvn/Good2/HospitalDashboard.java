package btvn.Good2;

import java.sql.*;
import java.util.*;

public class HospitalDashboard {
    /**
     * PHÂN TÍCH
     * 1. PHÂN TÍCH VẤN ĐỀ HIỆN TẠI:
     * - Nguyên nhân: Lỗi hiệu năng do "N+1 Select". Với 500 bệnh nhân, hệ thống cũ thực hiện
     * 501 truy vấn SQL (1 lấy ds bệnh nhân + 500 lấy ds dịch vụ theo từng người).
     * - Hệ quả: Quá tải Network I/O, thời gian phản hồi (Response Time) trễ từ 10-15 giây,
     * gây nguy hiểm trong bối cảnh cấp cứu cần dữ liệu tức thời.
     *
     * 2. GIẢI PHÁP ĐỀ XUẤT (GỘP DỮ LIỆU TẠI SQL & MAPPING TẠI RAM):
     * - Chiến lược: Sử dụng duy nhất 1 truy vấn SQL kết hợp 'LEFT JOIN' để lấy toàn bộ
     * thông tin bệnh nhân và dịch vụ trong một lần quét (Single Pass).
     * - Độ phức tạp: O(N) với N là số lượng dòng dữ liệu trả về từ Database.
     * - Hiệu năng: Giảm số lượng Connection từ 501 xuống còn 1. Response Time kỳ vọng < 1 giây.
     *
     * 3. KỸ THUẬT XỬ LÝ "BẪY NGHIỆP VỤ":
     * - Bẫy 1 (Hiệu năng): Sử dụng Map<Integer, PatientDTO> để gom nhóm dữ liệu dịch vụ
     * vào đúng bệnh nhân trên RAM, thay vì gọi Database nhiều lần.
     * - Bẫy 2 (Mất mát dữ liệu & Null):
     * + Sử dụng 'LEFT JOIN': Đảm bảo bệnh nhân mới nhập viện (chưa có dịch vụ)
     * vẫn xuất hiện trên Dashboard.
     * + Khởi tạo ArrayList trống: Luôn setServices(new ArrayList<>()) ngay khi tạo
     * đối tượng PatientDTO để tránh lỗi NullPointerException ở tầng Frontend/Client.
     * + Kiểm tra ID dịch vụ: Chỉ thêm vào danh sách khi ID dịch vụ khác 0 (tránh
     * tạo Object rỗng khi LEFT JOIN không tìm thấy dữ liệu bảng N).
     *
     * 4. KẾT LUẬN:
     * - Đây là phương án tối ưu nhất về mặt I/O mạng, giúp Dashboard hoạt động mượt mà
     * ngay cả khi số lượng bệnh nhân tăng vọt, đáp ứng tiêu chuẩn "thời gian vàng" của bệnh viện.
     */
    private static final String URL = "jdbc:mysql://localhost:3306/hospital";
    private static final String USER = "root";
    private static final String PASSWORD = "06072006";

    public static List<PatientDTO> getEmergencyDashboard() {
        List<PatientDTO> result = new ArrayList<>();

        String sql = """
                SELECT 
                    bn.maBenhNhan,
                    bn.tenBenhNhan,
                    bn.tuoi,
                    bn.gioiTinh,
                    dv.maDichVu,
                    dv.tenDichVu,
                    dv.loai,
                    dv.soLuong,
                    dv.thoiGianSuDung
                FROM BenhNhan bn
                LEFT JOIN DichVuSuDung dv 
                    ON bn.maBenhNhan = dv.maBenhNhan
                WHERE bn.khoa = ?
                  AND bn.trangThai = 'DangNamVien'
                ORDER BY bn.maBenhNhan, dv.thoiGianSuDung
                """;

        Map<Integer, PatientDTO> patientMap = new LinkedHashMap<>();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "Cấp cứu");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    int patientId = rs.getInt("maBenhNhan");

                    PatientDTO patient = patientMap.get(patientId);
                    if (patient == null) {
                        patient = new PatientDTO();
                        patient.setPatientId(patientId);
                        patient.setPatientName(rs.getString("tenBenhNhan"));
                        patient.setAge(rs.getInt("tuoi"));
                        patient.setGender(rs.getString("gioiTinh"));
                        patient.setServices(new ArrayList<>());
                        patientMap.put(patientId, patient);
                    }


                    int serviceId = rs.getInt("maDichVu");
                    if (!rs.wasNull()) {
                        ServiceDTO service = new  ServiceDTO();
                        service.setServiceId(serviceId);
                        service.setServiceName(rs.getString("tenDichVu"));
                        service.setType(rs.getString("loai"));
                        service.setQuantity(rs.getInt("soLuong"));
                        service.setUsedAt(rs.getTimestamp("thoiGianSuDung"));

                        patient.getServices().add(service);
                    }
                }
            }

            result = new ArrayList<>(patientMap.values());

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }

    public static void main(String[] args) {
        List<PatientDTO> list = getEmergencyDashboard();
        for (PatientDTO p : list) {
            System.out.println("Patient: " + p.getPatientName());
            if (p.getServices().isEmpty()) {
                System.out.println("  -> No services");
            } else {
                for (ServiceDTO s : p.getServices()) {
                    System.out.println("  -> " + s);
                }
            }
        }
    }
}
