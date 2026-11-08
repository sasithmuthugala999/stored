package com.example.stored.repository;

import com.example.stored.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySupplierId(Long supplierId);
    List<Product> findByStockLessThanEqual(Integer stock);
}
