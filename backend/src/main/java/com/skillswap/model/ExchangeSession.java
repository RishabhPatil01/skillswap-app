package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="exchange_sessions") public class ExchangeSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public SwapRequest swapRequest; @ManyToOne public User teacher; @ManyToOne public User learner;
 public Instant scheduledAt; public int durationMinutes; public String topic;
 @Enumerated(EnumType.STRING) public Enums.SessionStatus status=Enums.SessionStatus.SCHEDULED;
 public boolean teacherConfirmed; public boolean learnerConfirmed; public boolean rewardGranted; public Instant createdAt=Instant.now(); }