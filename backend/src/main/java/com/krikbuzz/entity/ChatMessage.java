package com.krikbuzz.entity;
import jakarta.persistence.*;
@Entity @Table(name="chat_messages")
public class ChatMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="match_id") public String matchId; @Column(name="user_id") public Long userId; public String text;
}
