package com.chatapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chatapp.entity.Message;
import com.chatapp.enums.MessageStatus;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
 
public interface MessageRepository extends JpaRepository<Message,Long> {
	
	List<Message>findByConversation_IdOrderByCreatedAtAsc(Long conversationalId);
	
	@Modifying
	@Transactional
	@Query("""
	    UPDATE Message m
	    SET m.messageStatus = :status
	    WHERE m.id = :messageId
	""")
	void updateMessageStatus(
	        @Param("messageId") Long messageId,
	        @Param("status") MessageStatus status
	);  
	
	
	
	
	
	
}
