package com.demo.ss14_b5.service;

import com.demo.ss14_b5.model.entity.*;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private SessionFactory sessionFactory;

    @Transactional
    public void deposit(Long userId, double amount) {
        if (amount <= 0) throw new RuntimeException("Số tiền nạp phải lớn hơn 0!");

        Session session = sessionFactory.getCurrentSession();
        Wallet wallet = session.find(Wallet.class, userId, LockModeType.PESSIMISTIC_WRITE);

        if (wallet == null) {
            Wallet newWallet = Wallet.builder()
                    .userId(userId)
                    .balance(amount)
                    .build();
            session.persist(newWallet);
        } else {
            wallet.setBalance(wallet.getBalance() + amount);
        }
    }

    @Transactional
    public void multiVendorCheckout(Long userId, Map<Long, Integer> cart) {
        Session session = sessionFactory.getCurrentSession();
        double totalBill = 0;

        Order order = Order.builder()
                .userId(userId)
                .createdAt(LocalDateTime.now())
                .build();
        session.persist(order);

        Wallet wallet = session.find(Wallet.class, userId, LockModeType.PESSIMISTIC_WRITE);
        if (wallet == null) throw new RuntimeException("Không tìm thấy ví của người dùng!");

        for (Map.Entry<Long, Integer> item : cart.entrySet()) {
            Product product = session.find(Product.class, item.getKey(), LockModeType.PESSIMISTIC_WRITE);

            if (product == null) throw new RuntimeException("Sản phẩm ID " + item.getKey() + " không tồn tại!");
            if (product.getStock() < item.getValue()) {
                throw new RuntimeException("Sản phẩm " + product.getName() + " hiện không đủ kho!");
            }

            double subTotal = product.getPrice() * item.getValue();
            totalBill += subTotal;

            product.setStock(product.getStock() - item.getValue());
            product.getVendor().setBalance(product.getVendor().getBalance() + subTotal);

            OrderDetail detail = OrderDetail.builder()
                    .order(order)
                    .product(product)
                    .quantity(item.getValue())
                    .priceAtPurchase(product.getPrice())
                    .build();
            session.persist(detail);
        }

        if (wallet.getBalance() < totalBill) {
            throw new RuntimeException("Ví không đủ tiền thanh toán! (Cần: " + totalBill + ")");
        }

        wallet.setBalance(wallet.getBalance() - totalBill);

        order.setTotalAmount(totalBill);
    }
}