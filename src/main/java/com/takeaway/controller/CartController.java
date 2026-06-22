package com.takeaway.controller;

import com.takeaway.dto.CartItemVO;
import com.takeaway.entity.CartItem;
import com.takeaway.entity.Product;
import com.takeaway.repository.ProductRepository;
import com.takeaway.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final ProductRepository productRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItemVO>> getCart(@PathVariable Long userId) {
        List<CartItem> items = cartService.getCart(userId);

        // Collect all productIds and fetch in one query
        List<Long> productIds = items.stream()
                .map(CartItem::getProductId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productRepository.findAllById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<CartItemVO> vos = items.stream().map(item -> {
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setUserId(item.getUserId());
            vo.setProductId(item.getProductId());
            vo.setQuantity(item.getQuantity());
            Product product = productMap.get(item.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setPrice(product.getPrice());
            }
            return vo;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(vos);
    }

    @PostMapping
    public ResponseEntity<CartItem> addToCart(@RequestBody CartItem cartItem) {
        return ResponseEntity.ok(cartService.addToCart(cartItem));
    }

    @PutMapping("/{itemId}/quantity")
    public ResponseEntity<CartItem> updateQuantity(@PathVariable Long itemId, @RequestBody java.util.Map<String, Integer> body) {
        return ResponseEntity.ok(cartService.updateQuantity(itemId, body.get("quantity")));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }
}
