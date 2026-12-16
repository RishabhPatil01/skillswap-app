package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MessageRepo extends JpaRepository<Message,Long> { List<Message> findByConversationOrderByCreatedAtAsc(Conversation c); }
