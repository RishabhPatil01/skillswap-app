package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AuthTokenRepo extends JpaRepository<AuthToken,Long> { Optional<AuthToken> findByTokenHash(String tokenHash); }
