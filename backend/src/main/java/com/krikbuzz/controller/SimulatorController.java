package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController public class SimulatorController {
 private final SimulatorService simulator; private final MatchService matches;
 public SimulatorController(SimulatorService s,MatchService m){simulator=s;matches=m;}
 @PostMapping("/api/matches/{id}/simulate") public Map<String,String> simulate(@PathVariable("id") String id){
  matches.require(id); simulator.bowl(id); return Map.of("status","ok");
 }
}
