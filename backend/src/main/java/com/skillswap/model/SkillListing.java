package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="skill_listings") public class SkillListing {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public User owner; public String title; public String category;
 @Column(length=2000) public String description; public String experienceLevel; public String availability;
 public int creditPrice; public boolean active=true; public Instant createdAt=Instant.now(); }
