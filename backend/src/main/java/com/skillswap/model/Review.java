package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="reviews",uniqueConstraints=@UniqueConstraint(columnNames={"session_id","reviewer_id"})) public class Review {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public ExchangeSession session; @ManyToOne public User reviewer; @ManyToOne public User reviewee;
 public int rating; @Column(length=1000) public String comment; public Instant createdAt=Instant.now(); }
