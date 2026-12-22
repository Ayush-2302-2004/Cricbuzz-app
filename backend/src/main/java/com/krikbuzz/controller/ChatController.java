package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController public class ChatController {
 private final ChatService service;
 public ChatController(ChatService s){service=s;}
 @PostMapping("/api/matches/{id}/chat")
 public ChatDto send(@PathVariable("id") String id,@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody ChatRequest r){
  return service.send(id,Long.valueOf(jwt.getSubject()),r.text());
 }
}
