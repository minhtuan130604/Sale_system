package com.example.Sale_system.repository;

import com.example.Sale_system.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(String category); // Tìm sản phẩm theo danh mục

    List<Product> findByPriceBetween(Double minPrice, Double maxPrice); // Tìm sản phẩm theo khoảng giá

    List<Product> findAllByOrderByPriceAsc(); // Lấy tất cả sản phẩm sắp xếp theo giá tăng dần

    List<Product> findAllByOrderByPriceDesc(); // Lấy tất cả sản phẩm sắp xếp theo giá giảm dần

    List<Product> findByNameContaining(String keyword); // Tìm sản phẩm theo tên chứa từ khóa

    List<Product> findByCategoryAndPriceBetween(String category, Double minPrice, Double maxPrice);

    List<Product> findByNameContainingAndCategory(String keyword, String category);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(String name, String category);

    List<Product> findByCategoryContainingAndNameContainingIgnoreCase(String category, String keyword);
}
