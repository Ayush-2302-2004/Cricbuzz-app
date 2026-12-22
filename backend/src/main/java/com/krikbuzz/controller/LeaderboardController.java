package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController public class LeaderboardController {
 private final LeaderboardService service;
 public LeaderboardController(LeaderboardService s){service=s;}
 @GetMapping("/api/matches/{id}/leaderboard") public Map<String,Object> top(@PathVariable("id") String id){ return Map.of("leaderboard",service.top(id)); }
}
