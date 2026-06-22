package com.takeaway.repository;

import com.takeaway.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByMerchantId(Long merchantId);
    List<Order> findByMerchantIdIn(List<Long> merchantIds);
    List<Order> findByCreateTimeBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
    long countByStatus(String status);
}
