package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="swap_requests") public class SwapRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public User requester; @ManyToOne public User recipient;
 @ManyToOne public SkillListing offeredSkill; @ManyToOne public SkillListing requestedSkill;
 @Enumerated(EnumType.STRING) public Enums.SwapMethod method; public int creditPrice;
 @Enumerated(EnumType.STRING) public Enums.SwapStatus status=Enums.SwapStatus.PENDING;
 @Column(length=1000) public String message; public Instant createdAt=Instant.now(); }
