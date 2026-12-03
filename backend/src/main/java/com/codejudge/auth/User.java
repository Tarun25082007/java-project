package com.codejudge.auth;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 128)
    private String displayName;

    @Column(nullable = false, length = 32)
    private String role; // STUDENT or INSTRUCTOR

    @Column(nullable = false)
    @Builder.Default
    private long tokenVersion = 0L;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
