package com.example.Sale_system.repository;

import com.example.Sale_system.model.SupportRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {
    java.util.List<SupportRequest> findByOwnerIdOrderByIdDesc(Long ownerId);
}
