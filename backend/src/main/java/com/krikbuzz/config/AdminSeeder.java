package com.krikbuzz.config;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
@Component public class AdminSeeder implements CommandLineRunner {
 private final UserRepository users; private final BCryptPasswordEncoder passwords;
 @Value("${ADMIN_EMAIL:}") String email; @Value("${ADMIN_PASSWORD:}") String password;
 public AdminSeeder(UserRepository u,BCryptPasswordEncoder p){users=u;passwords=p;}
 public void run(String... args){
  if(email.isBlank()||password.isBlank()||users.findByEmail(email).isPresent()) return;
  User u=new User(); u.email=email; u.name="Admin"; u.role="admin"; u.passwordHash=passwords.encode(password);
  users.save(u);
 }
}
