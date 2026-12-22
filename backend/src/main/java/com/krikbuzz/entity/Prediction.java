package com.krikbuzz.entity;
import jakarta.persistence.*;
@Entity @Table(name="predictions")
public class Prediction {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="user_id") public Long userId; @Column(name="match_id") public String matchId;
 @Column(name="run_no") public int runNo; public int innings; @Column(name="over_no") public int overNo;
 public String bucket; public Integer points;
}
