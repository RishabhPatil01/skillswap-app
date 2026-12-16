package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface NotificationRepo extends JpaRepository<Notification,Long> { List<Notification> findByUserOrderByCreatedAtDesc(User u); }
