package com.krikbuzz.entity;
import jakarta.persistence.*;
@Entity @Table(name="matches")
public class Match {
 @Id public String id; public String title;
 @Column(name="current_run") public int currentRun; @Column(name="last_seq") public long lastSeq;
}
