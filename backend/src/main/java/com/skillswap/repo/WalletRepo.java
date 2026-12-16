package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface WalletRepo extends JpaRepository<Wallet,Long> { Optional<Wallet> findByUser(User u); }
