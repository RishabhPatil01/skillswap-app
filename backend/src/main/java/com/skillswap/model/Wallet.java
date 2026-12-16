package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="wallets") public class Wallet {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne @JoinColumn(unique=true) public User user; public int balance; public int totalEarned; public int totalSpent;
 @Version public long version; }
