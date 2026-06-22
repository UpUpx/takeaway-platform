package com.takeaway.service;

import com.takeaway.entity.Order;
import com.takeaway.repository.CartItemRepository;
import com.takeaway.repository.OrderRepository;
import com.takeaway.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public Order createOrder(Order order) {
        order.setCreateTime(LocalDateTime.now());
        order.setStatus("PENDING_PAYMENT");
        if (order.getMerchantId() == null && order.getUserId() != null) {
            cartItemRepository.findByUserId(order.getUserId()).stream()
                .findFirst()
                .flatMap(item -> productRepository.findById(item.getProductId()))
                .ifPresent(p -> order.setMerchantId(p.getMerchantId()));
        }
        return orderRepository.save(order);
    }

    public Order payOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus("PAID");
        return orderRepository.save(order);
    }


    public Order completeOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus("DONE");
        return orderRepository.save(order);
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getMerchantOrders(Long merchantId) {
        return orderRepository.findByMerchantId(merchantId);
    }

    public Order updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
