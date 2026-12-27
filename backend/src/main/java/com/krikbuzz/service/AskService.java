package com.krikbuzz.service;
import com.krikbuzz.dto.AskResponse;
import com.krikbuzz.repository.BallRepository;
import org.springframework.stereotype.Service;
@Service public class AskService {
 private final BallRepository balls; private final ScoringService scoring; private final MatchService matches;
 public AskService(BallRepository b,
    ScoringService s,
    MatchService m){
        balls=b;scoring=s;matches=m;
    }
 public AskResponse ask(String matchId,String question){
  matches.require(matchId);
  var last=balls.findTopByMatchIdOrderBySeqDesc(matchId).orElse(null);
  if(last==null) return new AskResponse("No balls bowled yet.");
  var s=scoring.score(balls.findByMatchIdAndRunNoAndInnings(matchId,last.runNo,last.innings));
  String q=question.toLowerCase();
  if(q.contains("run rate")) return new AskResponse("Run rate is "+String.format("%.2f",s.runRate())+".");
  if(q.contains("how many wickets")) return new AskResponse("Wickets down: "+s.wickets()+".");
  if(q.contains("score")) return new AskResponse("Score is "+s.runs()+"/"+s.wickets()+" after "+s.overs()+" overs.");
  return new AskResponse("I cannot answer that from the match data.");
 }
}
