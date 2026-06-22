package com.takeaway.config;

import com.takeaway.entity.Product;
import com.takeaway.entity.User;
import com.takeaway.repository.ProductRepository;
import com.takeaway.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedDemoUser();
        seedProducts();
    }

    private void seedDemoUser() {
        if (userRepository.findByUsername("demo").isEmpty()) {
            User demo = new User();
            demo.setUsername("demo");
            demo.setPassword(passwordEncoder.encode("123456"));
            demo.setPhone("13800138000");
            demo.setAddress("北京市朝阳区示例路1号");
            userRepository.save(demo);
            System.out.println("[DataInitializer] Demo user created: demo / 123456");
        }
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("[DataInitializer] Admin user created: admin / admin123");
        }
        if (userRepository.findByUsername("merchant1").isEmpty()) {
            User m = new User();
            m.setUsername("merchant1");
            m.setPassword(passwordEncoder.encode("123456"));
            m.setRole("MERCHANT");
            userRepository.save(m);
            System.out.println("[DataInitializer] Merchant created: merchant1 / 123456");
        }
    }

    private void seedProducts() {
        Long merchantId = userRepository.findByUsername("merchant1")
            .map(User::getId).orElse(null);

        // Fix existing products with null merchantId
        productRepository.findAll().stream()
            .filter(p -> p.getMerchantId() == null)
            .forEach(p -> { p.setMerchantId(merchantId); productRepository.save(p); });

        if (productRepository.count() > 0) return;

        List<Product> products = List.of(
            product("黄焖鸡米饭", "鲜嫩鸡肉，浓郁酱汁，配米饭", "18.00", 50, merchantId),
            product("红烧牛肉面", "慢炖牛肉，汤底浓郁，面条劲道", "22.00", 40, merchantId),
            product("扬州炒饭", "蛋炒饭，粒粒分明，香气四溢", "16.00", 60, merchantId),
            product("炸鸡腿", "外酥里嫩，香辣可口，现炸现卖", "15.00", 80, merchantId),
            product("薯条（大份）", "金黄酥脆，搭配番茄酱", "8.00", 100, merchantId),
            product("煎饺（8个）", "皮薄馅足，底部金黄，一口一个", "12.00", 70, merchantId),
            product("珍珠奶茶", "台式经典，Q弹珍珠，香浓奶茶", "12.00", 200, merchantId),
            product("可乐（大杯）", "冰镇可口可乐，清爽解渴", "6.00", 150, merchantId),
            product("鲜榨橙汁", "新鲜橙子现榨，维C满满", "10.00", 80, merchantId),
            product("芒果布丁", "香甜芒果，嫩滑布丁，甜蜜一口", "10.00", 60, merchantId)
        );

        productRepository.saveAll(products);
        System.out.println("[DataInitializer] Seeded " + products.size() + " products.");
    }

    private Product product(String name, String desc, String price, int stock, Long merchantId) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setStock(stock);
        p.setMerchantId(merchantId);
        return p;
    }
}
