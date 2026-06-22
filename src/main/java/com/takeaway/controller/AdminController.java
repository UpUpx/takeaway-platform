package com.takeaway.controller;

import com.takeaway.entity.Order;
import com.takeaway.entity.Product;
import com.takeaway.entity.User;
import com.takeaway.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    private List<Long> parseIds(String merchantIds) {
        if (merchantIds == null || merchantIds.isBlank()) return List.of();
        return Arrays.stream(merchantIds.split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .map(Long::parseLong).collect(Collectors.toList());
    }

    @GetMapping("/stats")
    public ResponseEntity<List<Map<String, Object>>> getStats(
            @RequestParam(required = false) String merchantIds) {
        return ResponseEntity.ok(adminService.getStats(parseIds(merchantIds)));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders(
            @RequestParam(required = false) String merchantIds) {
        return ResponseEntity.ok(adminService.getOrders(parseIds(merchantIds)));
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam(required = false) String merchantIds) {
        return ResponseEntity.ok(adminService.getProducts(parseIds(merchantIds)));
    }

    @PostMapping("/orders/{id}/accept")
    public ResponseEntity<Order> acceptOrder(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.acceptOrder(id));
    }

    @PostMapping("/orders/{id}/deliver")
    public ResponseEntity<Order> deliverOrder(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.deliverOrder(id));
    }

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.ok(adminService.createProduct(product));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return ResponseEntity.ok(adminService.updateProduct(id, product));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }
}
