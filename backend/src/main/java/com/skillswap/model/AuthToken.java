package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="auth_tokens") public class AuthToken {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public User user; @Column(unique=true) public String tokenHash;
 @Enumerated(EnumType.STRING) public Enums.TokenType type; public Instant expiresAt; public boolean used; public Instant createdAt=Instant.now(); }
