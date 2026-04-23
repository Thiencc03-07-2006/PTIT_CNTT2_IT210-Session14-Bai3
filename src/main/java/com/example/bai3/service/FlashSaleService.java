package com.example.bai3.service;

import com.example.bai3.model.Order;
import com.example.bai3.model.Product;
import com.example.bai3.utils.HibernateUtils;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class FlashSaleService {
    public void flashSale(Long productId, Long customerId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Product product = session.createQuery(
                            "FROM Product p WHERE p.id = :id", Product.class)
                    .setParameter("id", productId)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .uniqueResult();
            if (product.getStock() <= 0) {
                throw new RuntimeException("Hết hàng");
            }
            product.setStock(product.getStock() - 1);
            Order order = new Order();
            order.setProductId(productId);
            order.setCustomerId(customerId);
            order.setQuantity(1);
            order.setStatus("PAID");
            session.persist(order);
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            System.out.println("Hệ thống đang bận, vui lòng thử lại sau");
        } finally {
            session.close();
        }
    }
}
