package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ReviewRepo extends JpaRepository<Review,Long> { List<Review> findByReviewee(User u); boolean existsBySessionAndReviewer(ExchangeSession s,User r); }
