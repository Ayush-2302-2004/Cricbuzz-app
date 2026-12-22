package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/matches")
public class MatchController {
 private final MatchService matches;
 public MatchController(MatchService m){matches=m;}
 @GetMapping public Map<String,Object> list(){ return Map.of("matches",matches.list()); }
 @GetMapping("/{id}/balls") public Map<String,Object> balls(@PathVariable("id") String id,@RequestParam(name="since",defaultValue="0") long since){
  return Map.of("balls",matches.ballsSince(id,since));
 }
}
