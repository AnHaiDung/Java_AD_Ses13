package btvn.Excellent;

import java.util.Scanner;

public class ReceptionView {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ReceptionController controller = new ReceptionController();

        while (true) {
            System.out.println("\n--- HỆ THỐNG TIẾP NHẬN 1 CHẠM - RIKKEI HOSPITAL ---");
            System.out.println("1. Xem danh sách giường trống");
            System.out.println("2. Tiếp nhận bệnh nhân nội trú");
            System.out.println("3. Thoát");
            System.out.print("Chọn chức năng: ");

            String choice = sc.nextLine();
            if (choice.equals("3")) break;

            switch (choice) {
                case "2":
                    try {
                        System.out.print("Nhập tên bệnh nhân: ");
                        String name = sc.nextLine();
                        System.out.print("Nhập tuổi: ");
                        int age = Integer.parseInt(sc.nextLine());
                        System.out.print("Chọn mã giường: ");
                        int bedId = Integer.parseInt(sc.nextLine());
                        System.out.print("Số tiền tạm ứng: ");
                        double amount = Double.parseDouble(sc.nextLine());

                        controller.processAdmission(name, age, bedId, amount);
                    } catch (NumberFormatException e) {
                        System.err.println(">>> LỖI: Vui lòng chỉ nhập số cho Tuổi, Mã giường và Tiền!");
                    }
                    break;
                case "1":
                    System.out.println("Chức năng hiển thị giường đang phát triển...");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
        System.out.println("Tạm biệt!");
    }
}
