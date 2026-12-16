package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface InterestRepo extends JpaRepository<LearningInterest,Long> { List<LearningInterest> findByOwner(User o); }
