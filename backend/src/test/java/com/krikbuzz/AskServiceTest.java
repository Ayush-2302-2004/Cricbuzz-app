package com.krikbuzz;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.service.AskService;
import com.krikbuzz.service.GeminiClient;
import com.krikbuzz.service.MatchService;
import com.krikbuzz.service.ScoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AskServiceTest {
  @Mock BallRepository balls;
  @Mock MatchService matches;
  @Mock GeminiClient gemini;
  AskService ask;

  @BeforeEach void setUp() {
    ask = new AskService(balls, new ScoringService(), matches, gemini);
  }

  private Ball ball(long seq, int runs, boolean legal, boolean wicket) {
    Ball b = new Ball();
    b.matchId = "demo";
    b.seq = seq;
    b.runNo = 1;
    b.innings = 1;
    b.overNo = 0;
    b.ballInOver = 1;
    b.runs = runs;
    b.legal = legal;
    b.wicket = wicket;
    return b;
  }

  private void withInnings(List<Ball> list) {
    when(balls.findTopByMatchIdOrderBySeqDesc("demo")).thenReturn(Optional.of(list.get(list.size() - 1)));
    when(balls.findByMatchIdAndRunNoAndInnings("demo", 1, 1)).thenReturn(list);
  }

  @Test void blankQuestion() {
    withInnings(List.of(ball(1, 1, true, false)));
    assertEquals("Please ask a question about the match.", ask.ask("demo", "  ").answer());
    verify(gemini, never()).generate(any());
  }

  @Test void keywordScoreFallbackWhenGeminiMissing() {
    withInnings(List.of(ball(1, 4, true, false), ball(2, 1, true, true)));
    when(gemini.isConfigured()).thenReturn(false);
    assertEquals("Score is 5/1 after 0.2 overs.", ask.ask("demo", "What is the score?").answer());
  }

  @Test void usesGeminiWhenConfigured() {
    withInnings(List.of(ball(1, 2, true, false)));
    when(gemini.isConfigured()).thenReturn(true);
    when(gemini.generate(anyString())).thenReturn(Optional.of("From stored data: 2/0 after 0.1 overs."));
    assertEquals("From stored data: 2/0 after 0.1 overs.", ask.ask("demo", "Summarise the innings so far").answer());
  }

  @Test void fallsBackWhenGeminiEmpty() {
    withInnings(List.of(ball(1, 1, true, false)));
    when(gemini.isConfigured()).thenReturn(true);
    when(gemini.generate(anyString())).thenReturn(Optional.empty());
    assertEquals("I cannot answer that from the match data.",
        ask.ask("demo", "Who is the top scorer?").answer());
  }

  @Test void noBallsYet() {
    when(balls.findTopByMatchIdOrderBySeqDesc("demo")).thenReturn(Optional.empty());
    assertEquals("No balls bowled yet.", ask.ask("demo", "score?").answer());
  }
}
