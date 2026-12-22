package com.krikbuzz.repository;
import com.krikbuzz.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BallRepository extends JpaRepository<Ball,Long>{
 java.util.Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);
 List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeq(String matchId,long seq);
 List<Ball> findByMatchIdAndRunNoAndInnings(String matchId,int runNo,int innings);
}
