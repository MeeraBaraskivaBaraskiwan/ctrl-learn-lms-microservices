package com.example.auth_service.Security;
import java.time.Instant;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Data;

@Entity
@Data
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, unique = true,length = 36)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;
}
