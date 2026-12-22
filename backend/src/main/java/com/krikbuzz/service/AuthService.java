package com.krikbuzz.service;
import com.krikbuzz.dto.*;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
@Service public class AuthService {
 private final UserRepository users; private final BCryptPasswordEncoder passwords; private final JwtEncoder jwt;
 public AuthService(UserRepository u,BCryptPasswordEncoder p,JwtEncoder j){users=u;passwords=p;jwt=j;}
 public AuthResponse signup(SignupRequest r){
  if(users.findByEmail(r.email()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT);
  User u=new User(); u.email=r.email(); u.name=r.name(); u.role="fan"; u.passwordHash=passwords.encode(r.password());
  return token(users.save(u));
 }
 public AuthResponse login(LoginRequest r){
  User u=users.findByEmail(r.email()).filter(x->passwords.matches(r.password(),x.passwordHash))
   .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  return token(u);
 }
 private AuthResponse token(User u){
  var claims=JwtClaimsSet.builder().subject(u.id.toString()).claim("role",u.role).expiresAt(Instant.now().plusSeconds(86400)).build();
  var t=jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
  return new AuthResponse(t,new AuthResponse.UserDto(u.id,u.email,u.name,u.role));
 }
}
