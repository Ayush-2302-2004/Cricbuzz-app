package com.krikbuzz.controller;
import com.krikbuzz.dto.*;
import com.krikbuzz.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController public class PredictionController {
 private final PredictionService service;
 public PredictionController(PredictionService s){service=s;}
 @PostMapping("/api/matches/{id}/predictions") @ResponseStatus(HttpStatus.CREATED)
 public void predict(@PathVariable("id") String id,@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody PredictionRequest r){
  service.predict(id,Long.valueOf(jwt.getSubject()),r);
 }
}
