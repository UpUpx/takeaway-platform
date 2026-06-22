package com.takeaway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.takeaway.config.JwtUtil;
import com.takeaway.entity.Order;
import com.takeaway.entity.Product;
import com.takeaway.entity.User;
import com.takeaway.repository.OrderRepository;
import com.takeaway.repository.ProductRepository;
import com.takeaway.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwtUtil;
    @Autowired UserRepository userRepository;
    @Autowired ProductRepository productRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired ObjectMapper objectMapper;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setup() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");
        userRepository.save(admin);

        User user = new User();
        user.setUsername("demo");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole("USER");
        userRepository.save(user);

        adminToken = jwtUtil.generateToken("admin", "ADMIN");
        userToken = jwtUtil.generateToken("demo", "USER");
    }

    // --- Auth: role in login response ---

    @Test
    void login_returnsRole() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void login_userRole() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"demo\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // --- Security: /api/admin/** requires ADMIN ---

    @Test
    void adminStats_withoutToken_returns403() throws Exception {
        mvc.perform(get("/api/admin/stats"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminStats_withUserToken_returns403() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminStats_withAdminToken_returns200() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todayOrders").exists())
                .andExpect(jsonPath("$.todayRevenue").exists())
                .andExpect(jsonPath("$.pendingOrders").exists());
    }

    // --- Admin: get all orders ---

    @Test
    void adminGetOrders_returnsAll() throws Exception {
        createOrder("PAID");
        createOrder("DONE");

        mvc.perform(get("/api/admin/orders")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // --- Admin: accept order (PAID -> ACCEPTED) ---

    @Test
    void acceptOrder_changesStatusToAccepted() throws Exception {
        Order order = createOrder("PAID");

        mvc.perform(post("/api/admin/orders/" + order.getId() + "/accept")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    // --- Admin: deliver order (ACCEPTED -> DELIVERING) ---

    @Test
    void deliverOrder_changesStatusToDelivering() throws Exception {
        Order order = createOrder("ACCEPTED");

        mvc.perform(post("/api/admin/orders/" + order.getId() + "/deliver")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERING"));
    }

    // --- Admin: update product ---

    @Test
    void updateProduct_updatesFields() throws Exception {
        Product p = createProduct("旧名称", "10.00", 50);
        String body = "{\"name\":\"新名称\",\"description\":\"新描述\",\"price\":15.00,\"stock\":30}";

        mvc.perform(put("/api/admin/products/" + p.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("新名称"))
                .andExpect(jsonPath("$.stock").value(30));
    }

    // --- Admin: delete product ---

    @Test
    void deleteProduct_removesProduct() throws Exception {
        Product p = createProduct("测试菜品", "8.00", 10);

        mvc.perform(delete("/api/admin/products/" + p.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/products"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // --- Admin: get all users ---

    @Test
    void getAllUsers_returnsAllUsers() throws Exception {
        mvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // --- Stats: today's orders counted correctly ---

    @Test
    void stats_todayOrdersCount() throws Exception {
        createOrder("PAID");
        createOrder("DONE");

        mvc.perform(get("/api/admin/stats")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todayOrders").value(2))
                .andExpect(jsonPath("$.pendingOrders").value(1));
    }

    // --- Helpers ---

    private Order createOrder(String status) {
        Order o = new Order();
        o.setUserId(1L);
        o.setTotalAmount(new BigDecimal("20.00"));
        o.setStatus(status);
        o.setAddress("测试地址");
        o.setCreateTime(LocalDateTime.now());
        return orderRepository.save(o);
    }

    private Product createProduct(String name, String price, int stock) {
        Product p = new Product();
        p.setName(name);
        p.setDescription("描述");
        p.setPrice(new BigDecimal(price));
        p.setStock(stock);
        return productRepository.save(p);
    }
}
