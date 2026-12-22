package com.krikbuzz.entity;
import jakarta.persistence.*;
@Entity @Table(name="balls")
public class Ball {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="match_id") public String matchId; public long seq;
 @Column(name="run_no") public int runNo; public int innings;
 @Column(name="over_no") public int overNo; @Column(name="ball_in_over") public int ballInOver;
 public boolean legal; public int runs; public String extra; public boolean wicket; public String commentary;
}
