package com.krikbuzz.repository;
import com.krikbuzz.entity.Match;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
public interface MatchRepository extends JpaRepository<Match,String>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select m from Match m where m.id = ?1") Match lock(String id);
}
