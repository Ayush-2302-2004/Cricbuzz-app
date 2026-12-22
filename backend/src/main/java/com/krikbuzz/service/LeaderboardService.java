package com.krikbuzz.service;
import com.krikbuzz.dto.LeaderboardRow;
import com.krikbuzz.repository.PredictionRepository;
import org.springframework.stereotype.Service;
import java.util.*;
@Service public class LeaderboardService {
 private final PredictionRepository predictions; private final MatchService matches;
 public LeaderboardService(PredictionRepository p,MatchService m){predictions=p;matches=m;}
 public List<LeaderboardRow> top(String matchId){
  matches.require(matchId);
  var out=new ArrayList<LeaderboardRow>();
  for(Object[] r:predictions.leaderboard(matchId)) out.add(new LeaderboardRow(out.size()+1,(String)r[0],((Number)r[1]).longValue()));
  return out;
 }
}
