package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AuditRepo extends JpaRepository<AuditLog,Long> { List<AuditLog> findAllByOrderByCreatedAtDesc(); }
