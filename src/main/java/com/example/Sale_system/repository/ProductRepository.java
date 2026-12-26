package com.example.Sale_system.repository;

import com.example.Sale_system.model.Product;
import org.springframework.data.jpa.repository.*;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    java.util.Optional<Product> findFirstByCategoryOrderById(String category);
    java.util.Optional<Product> findFirstByNameIgnoreCase(String name);
}
