package com.example.Sale_system.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

@Entity
public class ActiveSession {
    @Id
    private String sessionId;

    @Column(nullable = false)
    private Long userId;

    public ActiveSession() {}

    public ActiveSession(String sessionId, Long userId) {
        this.sessionId = sessionId;
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public Long getUserId() {
        return userId;
    }
}
