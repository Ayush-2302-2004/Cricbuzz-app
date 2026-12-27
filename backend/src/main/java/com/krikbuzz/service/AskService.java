package com.krikbuzz.service;

import com.krikbuzz.dto.AskResponse;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AskService {
  private static final Logger log = LoggerFactory.getLogger(AskService.class);

  private final BallRepository balls;
  private final ScoringService scoring;
  private final MatchService matches;
  private final GeminiClient gemini;

  public AskService(BallRepository b, ScoringService s, MatchService m, GeminiClient gemini) {
    balls = b;
    scoring = s;
    matches = m;
    this.gemini = gemini;
  }

  public AskResponse ask(String matchId, String question) {
    matches.require(matchId);
    if (question == null || question.isBlank()) {
      return new AskResponse("Please ask a question about the match.");
    }

    var last = balls.findTopByMatchIdOrderBySeqDesc(matchId).orElse(null);
    if (last == null) return new AskResponse("No balls bowled yet.");

    List<Ball> inningsBalls = balls.findByMatchIdAndRunNoAndInnings(matchId, last.runNo, last.innings);
    var score = scoring.score(inningsBalls);

    if (gemini.isConfigured()) {
      var answer = gemini.generate(buildPrompt(matchId, question.trim(), last, score, inningsBalls));
      if (answer.isPresent() && !answer.get().isBlank()) {
        log.info("Ask answered via Gemini for match {}", matchId);
        return new AskResponse(answer.get().trim());
      }
      log.info("Ask falling back to rules for match {} (Gemini unavailable or empty)", matchId);
    } else {
      log.info("Ask using rule fallback for match {} (GEMINI_API_KEY not set)", matchId);
    }

    return new AskResponse(ruleAnswer(question, score));
  }

  private String buildPrompt(String matchId, String question, Ball last, ScoringService.Score score, List<Ball> inningsBalls) {
    String recent = inningsBalls.stream()
        .sorted((a, b) -> Long.compare(a.seq, b.seq))
        .skip(Math.max(0, inningsBalls.size() - 12))
        .map(b -> String.format("seq=%d innings=%d over=%d.%d legal=%s runs=%d extra=%s wicket=%s",
            b.seq, b.innings, b.overNo, b.ballInOver, b.legal, b.runs,
            b.extra == null ? "-" : b.extra, b.wicket))
        .collect(Collectors.joining("\n"));

    return """
        You are the match Q&A assistant for a live cricket score app.
        For match stats (score, wickets, overs, run rate, deliveries): use ONLY the match data below. Never invent numbers, players, or events.
        For general cricket rules (for example LBW), you may give a short accurate explanation.
        If a match-specific fact is not in the data, say the information is unavailable.
        Keep the answer to one or two short sentences.

        Match id: %s
        Current innings: %d
        Score: %d/%d
        Overs (legal balls): %s
        Run rate: %.2f
        Last sequence: %d
        Recent deliveries:
        %s

        Fan question: %s
        """.formatted(
        matchId,
        last.innings,
        score.runs(),
        score.wickets(),
        score.overs(),
        score.runRate(),
        last.seq,
        recent.isBlank() ? "(none)" : recent,
        question);
  }

  /** Existing keyword rules — used when Gemini is missing or fails. */
  String ruleAnswer(String question, ScoringService.Score s) {
    String q = question.toLowerCase();
    if (q.contains("run rate")) return "Run rate is " + String.format("%.2f", s.runRate()) + ".";
    if (q.contains("how many wickets")) return "Wickets down: " + s.wickets() + ".";
    if (q.contains("score")) return "Score is " + s.runs() + "/" + s.wickets() + " after " + s.overs() + " overs.";
    return "I cannot answer that from the match data.";
  }
}
