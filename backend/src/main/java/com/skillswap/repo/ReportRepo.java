package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ReportRepo extends JpaRepository<Report,Long> { List<Report> findAllByOrderByCreatedAtDesc(); }
