package com.takeaway.controller;

import com.takeaway.entity.Order;
import com.takeaway.entity.Product;
import com.takeaway.entity.User;
import com.takeaway.service.OrderService;
import com.takeaway.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.takeaway.service.UserService;
import java.util.List;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {
    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;

    private Long getMerchantId(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        if (user == null) throw new RuntimeException("Merchant user not found: " + auth.getName());
        return user.getId();
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(Authentication auth) {
        return ResponseEntity.ok(productService.findByMerchantId(getMerchantId(auth)));
    }

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product, Authentication auth) {
        product.setMerchantId(getMerchantId(auth));
        return ResponseEntity.ok(productService.save(product));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product, Authentication auth) {
        product.setId(id);
        product.setMerchantId(getMerchantId(auth));
        return ResponseEntity.ok(productService.save(product));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.getMerchantOrders(getMerchantId(auth)));
    }

    @PostMapping("/orders/{id}/accept")
    public ResponseEntity<Order> acceptOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.updateStatus(id, "ACCEPTED"));
    }

    @PostMapping("/orders/{id}/deliver")
    public ResponseEntity<Order> deliverOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.updateStatus(id, "DELIVERING"));
    }
}
