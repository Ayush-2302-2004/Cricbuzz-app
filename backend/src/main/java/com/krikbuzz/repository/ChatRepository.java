package com.krikbuzz.repository;
import com.krikbuzz.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChatRepository extends JpaRepository<ChatMessage,Long>{}
