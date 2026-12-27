package com.krikbuzz.websocket;
import com.krikbuzz.dto.BallDto;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.service.MatchService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.*;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;
import java.util.*;
@Component public class MatchSocketHandler extends TextWebSocketHandler {
 private static class Client { WebSocketSession session; String matchId; long last; }
 private final Map<String,Client> clients=new HashMap<>();
 private final MatchService matches; private final JsonMapper json;
 public MatchSocketHandler(MatchService m,JsonMapper j){matches=m;json=j;
    
 }
 @Override public synchronized void afterConnectionEstablished(WebSocketSession s){
  var q=UriComponentsBuilder.fromUri(s.getUri()).build().getQueryParams();
  Client c=new Client();
  c.session=new ConcurrentWebSocketSessionDecorator(s,5000,4*1024*1024);
  c.matchId=Objects.requireNonNullElse(q.getFirst("matchId"),"demo");
  c.last=Long.parseLong(Objects.requireNonNullElse(q.getFirst("since"),"0"));
  clients.put(s.getId(),c);
  matches.ballsSince(c.matchId,c.last).forEach(b->sendBall(c,b));
 }
 public synchronized void broadcast(Ball b){
  var dto=BallDto.of(b);
  clients.values().forEach(c->{ if(c.matchId.equals(b.matchId)) sendBall(c,dto); });
 }
 public synchronized void publish(String matchId,Object message){
  clients.values().forEach(c->{ if(c.matchId.equals(matchId)) send(c,message); });
 }
 private void sendBall(Client c,BallDto b){
  if(b.seq()>c.last){ send(c,b); c.last=b.seq(); }
 }
 private void send(Client c,Object message){
  try{ c.session.sendMessage(new TextMessage(json.writeValueAsString(message))); }
  catch(Exception e){ try{c.session.close();}catch(Exception ignored){} }
 }
 @Override public synchronized void afterConnectionClosed(WebSocketSession s,CloseStatus st){ clients.remove(s.getId()); }
}
