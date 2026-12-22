package com.krikbuzz.service;
import com.krikbuzz.dto.ChatDto;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.repository.*;
import com.krikbuzz.websocket.MatchSocketHandler;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service public class ChatService {
 private static final List<String> BLOCKED=List.of("idiot","stupid","moron");
 private final Map<Long,Deque<Long>> hits=new HashMap<>();
 private final ChatRepository chats; private final UserRepository users; private final MatchService matches; private final MatchSocketHandler socket;
 public ChatService(ChatRepository c,UserRepository u,MatchService m,MatchSocketHandler s){chats=c;users=u;matches=m;socket=s;}
 private synchronized void limit(Long userId){
  long now=System.currentTimeMillis();
  var q=hits.computeIfAbsent(userId,k->new ArrayDeque<>());
  while(!q.isEmpty()&&now-q.peek()>10_000) q.poll();
  if(q.size()>=5) throw new ResponseStatusException(HttpStatusCode.valueOf(429));
  q.add(now);
 }
 public ChatDto send(String matchId,Long userId,String text){
  matches.require(matchId); limit(userId);
  if(BLOCKED.stream().anyMatch(text.toLowerCase()::contains)) throw new ResponseStatusException(HttpStatusCode.valueOf(422));
  ChatMessage m=new ChatMessage(); m.matchId=matchId; m.userId=userId; m.text=text;
  chats.save(m);
  var dto=new ChatDto("chat",m.id,users.findById(userId).orElseThrow().name,text);
  socket.publish(matchId,dto);
  return dto;
 }
}
