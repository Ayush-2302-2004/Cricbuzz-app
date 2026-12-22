package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController public class AskController {
 private final AskService service;
 public AskController(AskService s){service=s;}
 @PostMapping("/api/matches/{id}/ask") public AskResponse ask(@PathVariable("id") String id,@Valid @RequestBody AskRequest r){ return service.ask(id,r.question()); }
}
