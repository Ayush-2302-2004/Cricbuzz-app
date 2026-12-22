package com.krikbuzz.service;
import com.krikbuzz.dto.PredictionRequest;
import com.krikbuzz.entity.*;
import com.krikbuzz.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service public class PredictionService {
 private final PredictionRepository predictions; private final MatchRepository matches; private final BallRepository balls; private final ScoringService scoring;
 public PredictionService(PredictionRepository p,MatchRepository m,BallRepository b,ScoringService s){predictions=p;matches=m;balls=b;scoring=s;}
 @Transactional public void predict(String matchId,Long userId,PredictionRequest r){
  Match m=matches.lock(matchId);
  if(m==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  var last=balls.findTopByMatchIdOrderBySeqDesc(matchId).orElse(null);
  boolean started=last!=null && last.runNo==m.currentRun && (r.innings()<last.innings || r.innings()==last.innings && r.over()<=last.overNo);
  if(started || predictions.existsByUserIdAndMatchIdAndRunNoAndInningsAndOverNo(userId,matchId,m.currentRun,r.innings(),r.over()))
   throw new ResponseStatusException(HttpStatus.CONFLICT);
  Prediction p=new Prediction();
  p.userId=userId; p.matchId=matchId; p.runNo=m.currentRun; p.innings=r.innings(); p.overNo=r.over(); p.bucket=r.bucket();
  predictions.save(p);
 }
 @Transactional public void scoreIfOverDone(Ball b){
  var list=balls.findByMatchIdAndRunNoAndInnings(b.matchId,b.runNo,b.innings);
  if(!(b.legal&&b.ballInOver==6) && scoring.score(list).wickets()<10) return;
  int runs=list.stream().filter(x->x.overNo==b.overNo).mapToInt(x->x.runs).sum();
  int actual=runs<=5?0:runs<=10?1:2;
  for(var p:predictions.findByMatchIdAndRunNoAndInningsAndOverNoAndPointsIsNull(b.matchId,b.runNo,b.innings,b.overNo)){
   int gap=Math.abs(List.of("0-5","6-10","11+").indexOf(p.bucket)-actual);
   p.points=gap==0?10:gap==1?3:0;
  }
 }
}
