package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="learning_interests") public class LearningInterest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public User owner; public String title; public String category; public String experienceLevel;
 @Column(length=1000) public String goals; public Instant createdAt=Instant.now(); }
