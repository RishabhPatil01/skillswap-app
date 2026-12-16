package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="users") public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String fullName; @Column(unique=true,nullable=false) public String email;
 public String passwordHash; @Enumerated(EnumType.STRING) public Enums.Role role=Enums.Role.STUDENT;
 public boolean emailVerified; public String collegeName; @Column(length=1000) public String bio;
 @Enumerated(EnumType.STRING) public Enums.VerificationStatus verificationStatus=Enums.VerificationStatus.PENDING;
 public int failedAttempts; public Instant lockedUntil; public Instant createdAt=Instant.now(); }
