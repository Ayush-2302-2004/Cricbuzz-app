package com.krikbuzz.service;
import com.krikbuzz.websocket.MatchSocketHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service public class SimulatorService {
 private final BallService balls; 
 private final PredictionService predictions; 
 private final MatchSocketHandler socket;
 public SimulatorService(BallService b,
    PredictionService p,
    MatchSocketHandler s){
        balls=b;predictions=p;socket=s;
    }
 @Scheduled(fixedRate=3000) public void tick(){ 
    bowl("demo"); 
}
 public synchronized void bowl(String matchId){
  var ball=balls.next(matchId);
  socket.broadcast(ball);
  predictions.scoreIfOverDone(ball);
 }
}
