package com.example.Sale_system.repository;

import com.example.Sale_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from User u where u.id = ?1")
    Optional<User> lockById(Long id);
    Optional<User> findByUsername(String username); // Tìm user theo tên đăng nhập

    List<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

    Optional<Object> findByEmail(String adminEmail);

    List<User> findByNameContainingOrEmailContaining(String name, String email);

    Optional<User> findById(Long id);

    long countByRole(String role); // ✅ Đếm số lượng khách hàng theo vai trò

}
