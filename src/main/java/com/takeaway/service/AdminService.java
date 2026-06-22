package com.takeaway.service;

import com.takeaway.entity.Order;
import com.takeaway.entity.Product;
import com.takeaway.entity.User;
import com.takeaway.repository.OrderRepository;
import com.takeaway.repository.ProductRepository;
import com.takeaway.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<Map<String, Object>> getStats(List<Long> merchantIds) {
        List<User> merchants = merchantIds == null || merchantIds.isEmpty()
            ? userRepository.findByRole("MERCHANT")
            : userRepository.findAllById(merchantIds).stream()
                .filter(u -> "MERCHANT".equals(u.getRole())).collect(Collectors.toList());

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        List<Order> todayOrders = orderRepository.findByCreateTimeBetween(start, end);

        return merchants.stream().map(m -> {
            List<Order> mine = todayOrders.stream()
                .filter(o -> m.getId().equals(o.getMerchantId())).collect(Collectors.toList());
            BigDecimal revenue = mine.stream().map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            long pending = orderRepository.findByMerchantId(m.getId()).stream()
                .filter(o -> "PAID".equals(o.getStatus())).count();
            Map<String, Object> s = new HashMap<>();
            s.put("merchantId", m.getId());
            s.put("merchantName", m.getUsername());
            s.put("todayOrders", mine.size());
            s.put("todayRevenue", revenue);
            s.put("pendingOrders", pending);
            return s;
        }).collect(Collectors.toList());
    }

    public List<Order> getOrders(List<Long> merchantIds) {
        if (merchantIds == null || merchantIds.isEmpty()) return orderRepository.findAll();
        return orderRepository.findByMerchantIdIn(merchantIds);
    }

    public List<Product> getProducts(List<Long> merchantIds) {
        if (merchantIds == null || merchantIds.isEmpty()) return productRepository.findAll();
        return productRepository.findByMerchantIdIn(merchantIds);
    }

    public Order acceptOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus("ACCEPTED");
        return orderRepository.save(order);
    }

    public Order deliverOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus("DELIVERING");
        return orderRepository.save(order);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updated) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setName(updated.getName());
        product.setDescription(updated.getDescription());
        product.setPrice(updated.getPrice());
        product.setStock(updated.getStock());
        if (updated.getMerchantId() != null) product.setMerchantId(updated.getMerchantId());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
