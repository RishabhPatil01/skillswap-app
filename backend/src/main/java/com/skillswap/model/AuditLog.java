package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="audit_logs") public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String actorEmail; public String action; @Column(length=1000) public String details; public Instant createdAt=Instant.now(); }
