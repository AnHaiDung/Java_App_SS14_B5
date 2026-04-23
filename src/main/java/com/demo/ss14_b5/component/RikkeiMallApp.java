package com.demo.ss14_b5.component;

import java.util.Scanner;

import com.demo.ss14_b5.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

@Component
public class RikkeiMallApp implements CommandLineRunner {

    @Autowired
    private PaymentService paymentService;

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== RIKKEI MALL - MULTI-VENDOR SYSTEM ===");
            System.out.println("1. Deposit Money (Nạp tiền ví)");
            System.out.println("2. Multi-Vendor Checkout (Thanh toán đa bên)");
            System.out.println("0. Exit (Thoát)");
            System.out.print("Chọn chức năng: ");

            String choice = sc.nextLine();
            switch (choice) {
                case "1":
                    try {
                        System.out.print("Nhập số tiền nạp: ");
                        double amt = Double.parseDouble(sc.nextLine());
                        paymentService.deposit(1L, amt);
                        System.out.println(" Nạp tiền thành công!");
                    } catch (NumberFormatException e) {
                        System.err.println("Vui lòng nhập số tiền hợp lệ!");
                    } catch (Exception e) {
                        System.err.println("ROLLBACK " + e.getMessage());
                    }
                    break;

                case "2":
                    try {
                        System.out.println(" Đang xử lý thanh toán đa bên...");
                        Map<Long, Integer> cart = new HashMap<>();
                        cart.put(1L, 1);
                        cart.put(2L, 1);

                        paymentService.multiVendorCheckout(1L, cart);
                        System.out.println(" Toàn bộ đơn hàng đã được thanh toán!");
                    } catch (Exception e) {
                        System.err.println(" Giao dịch thất bại: " + e.getMessage());
                        System.err.println(" Dữ liệu kho và ví đã được khôi phục.");
                    }
                    break;

                case "0":
                    System.out.println("Cảm ơn bạn đã sử dụng Rikkei Mall");
                    System.exit(0);
                    break;

                default:
                    System.out.println(" Lựa chọn không hợp lệ!");
                    break;
            }
        }
    }
}
