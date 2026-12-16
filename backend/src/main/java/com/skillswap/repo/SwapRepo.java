package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SwapRepo extends JpaRepository<SwapRequest,Long> { List<SwapRequest> findByRequesterOrRecipientOrderByCreatedAtDesc(User a,User b); boolean existsByRequesterAndRequestedSkillAndStatus(User r,SkillListing s,Enums.SwapStatus st); }
