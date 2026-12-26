package com.example.Sale_system.repository;

import com.example.Sale_system.model.ActiveSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ActiveSessionRepository extends JpaRepository<ActiveSession, String> {
    Optional<ActiveSession> findBySessionId(String sessionId);
}

