package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="conversations") public class Conversation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne @JoinColumn(unique=true) public SwapRequest swapRequest; @ManyToOne public User participantA; @ManyToOne public User participantB; }
