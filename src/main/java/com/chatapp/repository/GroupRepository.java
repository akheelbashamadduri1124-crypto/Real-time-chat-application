package com.chatapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chatapp.entity.ChatGroup;

public interface GroupRepository extends JpaRepository<ChatGroup,Long> {
	
	
	

}
