package com.skillswap.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="credit_transactions",uniqueConstraints=@UniqueConstraint(columnNames={"reference","type","wallet_id"})) public class CreditTx {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public Wallet wallet; public int amount; @Enumerated(EnumType.STRING) public Enums.TxType type;
 public String reference; public Instant createdAt=Instant.now(); }
