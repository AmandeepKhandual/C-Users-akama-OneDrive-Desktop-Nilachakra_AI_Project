package com.nilachakra.data.repository;

import com.nilachakra.data.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepo extends JpaRepository<Conversation,Long> {
    
    List<Conversation> findByUserName(String userName);

}
