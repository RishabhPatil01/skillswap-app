package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SkillRepo extends JpaRepository<SkillListing,Long> { List<SkillListing> findByActiveTrueOrderByCreatedAtDesc(); List<SkillListing> findByOwner(User o); }
