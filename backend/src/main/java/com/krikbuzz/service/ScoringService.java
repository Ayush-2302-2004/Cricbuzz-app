package com.krikbuzz.service;
import com.krikbuzz.entity.Ball;
import org.springframework.stereotype.Service;
import java.util.List;
@Service public class ScoringService {
 public record Score(int runs,int wickets,int legalBalls){
  public String overs(){ return legalBalls/6+"."+legalBalls%6; }
  public double runRate(){ return legalBalls==0?0:runs*6.0/legalBalls; }
 }
 public Score score(List<Ball> balls){
  int r=0,w=0,l=0;
  for(Ball b:balls){ r+=b.runs; if(b.wicket)w++; if(b.legal)l++; }
  return new Score(r,w,l);
 }
}
