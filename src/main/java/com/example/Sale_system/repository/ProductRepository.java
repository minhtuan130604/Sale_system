package com.example.Sale_system.repository;

import com.example.Sale_system.model.Product;
import org.springframework.data.jpa.repository.*;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Query("select p from Product p where p.id in (select min(x.id) from Product x group by x.category)")
    java.util.List<Product> categoryCovers();
    java.util.Optional<Product> findFirstByNameIgnoreCase(String name);
}
