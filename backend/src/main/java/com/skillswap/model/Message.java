package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="messages") public class Message {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public Conversation conversation; @ManyToOne public User sender;
 @Column(length=4000) public String body; public Instant createdAt=Instant.now(); }
