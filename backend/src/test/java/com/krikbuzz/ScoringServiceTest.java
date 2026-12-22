package com.krikbuzz;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.service.ScoringService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ScoringServiceTest {
 @Test void wideAddsRunNotBall(){
  Ball b=new Ball(); b.runs=1; b.legal=false;
  var s=new ScoringService().score(List.of(b));
  assertEquals(1,s.runs()); assertEquals("0.0",s.overs());
 }
}
