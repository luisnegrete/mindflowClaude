package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * Entidad JPA que mapea la tabla `users` del schema v1.3.
 *
 * Implementa UserDetails indirectamente a través de UserDetailsServiceImpl,
 * manteniendo la entidad limpia de dependencias de Spring Security.
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // BCrypt hash — nunca se expone en respuestas JSON
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Builder.Default
    @Column(nullable = false)
    private Integer level = 1;

    @Builder.Default
    @Column(name = "experience_points", nullable = false)
    private Integer experiencePoints = 0;

    @Builder.Default
    @Column(name = "streak_count", nullable = false)
    private Integer streakCount = 0;

    @Builder.Default
    @Column(name = "streak_frozen", nullable = false)
    private Boolean streakFrozen = false;

    @Column(name = "streak_freeze_expires_at")
    private LocalDate streakFreezeExpiresAt;

    @Builder.Default
    @Column(name = "streak_freeze_count", nullable = false)
    private Integer streakFreezeCount = 0;

    @Column(name = "last_streak_date")
    private LocalDate lastStreakDate;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();
}