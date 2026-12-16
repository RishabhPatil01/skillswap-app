package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ConversationRepo extends JpaRepository<Conversation,Long> { Optional<Conversation> findBySwapRequest(SwapRequest s); List<Conversation> findByParticipantAOrParticipantB(User a,User b); }
