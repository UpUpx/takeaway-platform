package com.takeaway.repository;

import com.takeaway.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByMerchantId(Long merchantId);
    List<Product> findByMerchantIdIn(List<Long> merchantIds);
}
