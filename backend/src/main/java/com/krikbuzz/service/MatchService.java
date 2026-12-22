package com.krikbuzz.service;
import com.krikbuzz.dto.*;
import com.krikbuzz.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service public class MatchService {
 private final MatchRepository matches; private final BallRepository balls;
 public MatchService(MatchRepository m,BallRepository b){matches=m;balls=b;}
 public void require(String id){ if(!matches.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); }
 public List<MatchDto> list(){ return matches.findAll().stream().map(m->new MatchDto(m.id,m.title,m.lastSeq)).toList(); }
 public List<BallDto> ballsSince(String id,long since){
  require(id);
  return balls.findByMatchIdAndSeqGreaterThanOrderBySeq(id,since).stream().map(BallDto::of).toList();
 }
}
