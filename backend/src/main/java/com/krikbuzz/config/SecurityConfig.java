package com.krikbuzz.config;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import javax.crypto.spec.SecretKeySpec;
@Configuration public class SecurityConfig {
 @Value("${app.jwt-secret}") String secret;
 private SecretKeySpec key(){ return new SecretKeySpec(secret.getBytes(),"HmacSHA256"); }
 @Bean JwtEncoder encoder(){ return new NimbusJwtEncoder(new ImmutableSecret<>(key())); }
 @Bean JwtDecoder decoder(){ return NimbusJwtDecoder.withSecretKey(key()).macAlgorithm(MacAlgorithm.HS256).build(); }
 @Bean BCryptPasswordEncoder passwords(){ return new BCryptPasswordEncoder(); }
 @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
  var roles=new JwtGrantedAuthoritiesConverter();
  roles.setAuthoritiesClaimName("role"); roles.setAuthorityPrefix("ROLE_");
  var conv=new JwtAuthenticationConverter(); conv.setJwtGrantedAuthoritiesConverter(roles);
  return http.csrf(c->c.disable())
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/ws","/","/index.html","/assets/**","/error").permitAll()
    .requestMatchers(HttpMethod.GET,"/api/**").permitAll()
    .requestMatchers("/api/matches/*/simulate").hasRole("admin")
    .anyRequest().authenticated())
   .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(conv))).build();
 }
}
