package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="reports") public class Report {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public User reporter; public String targetType; public Long targetId;
 @Column(length=1000) public String reason; public String status="OPEN"; public Instant createdAt=Instant.now(); }
