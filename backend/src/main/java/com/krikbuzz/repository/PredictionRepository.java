package com.krikbuzz.repository;
import com.krikbuzz.entity.Prediction;
import org.springframework.data.jpa.repository.*;
import java.util.List;
public interface PredictionRepository extends JpaRepository<Prediction,Long>{
 boolean existsByUserIdAndMatchIdAndRunNoAndInningsAndOverNo(Long userId,String matchId,int runNo,int innings,int overNo);
 List<Prediction> findByMatchIdAndRunNoAndInningsAndOverNoAndPointsIsNull(String matchId,int runNo,int innings,int overNo);
 @Query("select u.name, sum(p.points) from Prediction p, User u where u.id=p.userId and p.matchId=?1 and p.points is not null group by u.id, u.name order by sum(p.points) desc")
 List<Object[]> leaderboard(String matchId);
}
