package com.krikbuzz.entity;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String email; @Column(name="password_hash") public String passwordHash; public String name; public String role;
}
