package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SessionRepo extends JpaRepository<ExchangeSession,Long> { List<ExchangeSession> findByTeacherOrLearnerOrderByScheduledAtAsc(User a,User b); }
