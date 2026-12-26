package com.example.Sale_system.service;

import com.example.Sale_system.model.Product;
import com.example.Sale_system.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Lấy tất cả sản phẩm
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Tìm sản phẩm theo ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id); // Cách gọi đúng của phương thức findById trong ProductRepository
    }


    // Tạo mới một sản phẩm
    public Product createProduct(Product product) {
        Product savedProduct = productRepository.save(product);
        System.out.println("🛒 Đã tạo sản phẩm mới: " + savedProduct.getName());
        return savedProduct;
    }


    // Cập nhật thông tin sản phẩm theo ID
    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setCategory(updatedProduct.getCategory()); // Cập nhật thêm danh mục
            product.setImageUrl(updatedProduct.getImageUrl()); // Cập nhật đường dẫn ảnh
            return productRepository.save(product);
        }).orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
    }

    public List<Product> searchProducts(String category, Double minPrice, Double maxPrice) {
        if (category == null || category.isEmpty()) {
            return productRepository.findByPriceBetween(minPrice, maxPrice);
        }
        return productRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice);
    }



    public void saveProduct(Product product) {
        if (product == null || product.getName() == null || product.getName().isEmpty() || product.getPrice() == null) {
            throw new IllegalArgumentException("Tên sản phẩm và giá không được để trống!");
        }

        // Nếu sản phẩm chưa có ảnh, đặt ảnh mặc định
        if (product.getImageUrl() == null || product.getImageUrl().isEmpty()) {
            product.setImageUrl("/default-image.jpg");
        }

        productRepository.save(product);
        System.out.println("✅ Đã lưu sản phẩm: " + product.getName() + ", Ảnh: " + product.getImageUrl());
    }


    // Tìm kiếm sản phẩm theo danh mục
    public List<Product> findByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    // Lấy tất cả sản phẩm
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // Phương thức tìm kiếm sản phẩm theo danh mục và từ khóa
    public List<Product> searchByCategoryAndKeyword(String category, String keyword) {
        return productRepository.findByCategoryContainingAndNameContainingIgnoreCase(category, keyword);
    }



    // Xóa sản phẩm theo ID
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Lấy danh sách sản phẩm với bộ lọc đầy đủ
    public List<Product> getFilteredProducts(String category, Double minPrice, Double maxPrice, String sort, String keyword) {
        List<Product> filteredProducts = productRepository.findAll();

        // Lọc theo danh mục nếu có
        if (category != null && !category.isEmpty()) {
            filteredProducts = filteredProducts.stream()
                    .filter(p -> p.getCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }

        // Lọc theo khoảng giá nếu có
        if (minPrice != null || maxPrice != null) {
            filteredProducts = filteredProducts.stream()
                    .filter(p -> (minPrice == null || p.getPrice() >= minPrice) &&
                            (maxPrice == null || p.getPrice() <= maxPrice))
                    .collect(Collectors.toList());
        }

        // Lọc theo từ khóa nếu có
        if (keyword != null && !keyword.isEmpty()) {
            filteredProducts = filteredProducts.stream()
                    .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Sắp xếp theo giá nếu có
        if ("asc".equalsIgnoreCase(sort)) {
            filteredProducts = filteredProducts.stream()
                    .sorted(Comparator.comparing(Product::getPrice))
                    .collect(Collectors.toList());
        } else if ("desc".equalsIgnoreCase(sort)) {
            filteredProducts = filteredProducts.stream()
                    .sorted(Comparator.comparing(Product::getPrice).reversed())
                    .collect(Collectors.toList());
        }

        return filteredProducts;
    }

}
