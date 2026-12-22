package com.krikbuzz.service;
import com.krikbuzz.entity.*;
import com.krikbuzz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Random;
@Service public class BallService {
 private final BallRepository balls; private final MatchRepository matches; private final ScoringService scoring;
 private final Random random=new Random(7);
 public BallService(BallRepository b,MatchRepository m,ScoringService s){balls=b;matches=m;scoring=s;}
 private boolean done(ScoringService.Score s){ return s.legalBalls()>=120||s.wickets()>=10; }
 private ScoringService.Score score(Match m,int innings){ return scoring.score(balls.findByMatchIdAndRunNoAndInnings(m.id,m.currentRun,innings)); }
 @Transactional public Ball next(String matchId){
  Match m=matches.lock(matchId);
  int innings=1; var s=score(m,1);
  if(done(s)){
   innings=2; s=score(m,2);
   if(done(s)){ m.currentRun++; innings=1; s=new ScoringService.Score(0,0,0); }
  }
  Ball b=new Ball();
  b.matchId=matchId; b.seq=++m.lastSeq; b.runNo=m.currentRun; b.innings=innings;
  b.overNo=s.legalBalls()/6+1; b.ballInOver=s.legalBalls()%6+1;
  int x=random.nextInt(100);
  b.legal=x>=4; b.extra=b.legal?null:"WIDE"; b.wicket=x>=95;
  b.runs=!b.legal?1:b.wicket?0:new int[]{0,0,1,1,1,2,4,6}[random.nextInt(8)];
  return balls.save(b);
 }
}
