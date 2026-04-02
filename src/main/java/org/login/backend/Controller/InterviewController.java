package org.login.backend.Controller;

import org.login.backend.Entity.InterviewAnswer;
import org.login.backend.Entity.InterviewSession;
import org.login.backend.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
@CrossOrigin(origins = "http://localhost:3000") // your React port
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    // ── 1. START a new interview session ──────────────────────────
    // React calls this when user picks interviewer + topic
    // POST /api/interview/start
    // Body: { "username": "john", "interviewerGender": "MALE", "topic": "JAVA" }
    @PostMapping("/start")
    public ResponseEntity<InterviewSession> startSession(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String gender   = request.get("interviewerGender");
        String topic    = request.get("topic");

        InterviewSession session = 
                interviewService.startSession(username, gender, topic);

        return ResponseEntity.ok(session);
    }

    // ── 2. GET next question ───────────────────────────────────────
    // React calls this to get what the interviewer should speak
    // GET /api/interview/{sessionId}/question/{questionNumber}
    @GetMapping("/{sessionId}/question/{questionNumber}")
    public ResponseEntity<Map<String, String>> getQuestion(
            @PathVariable Long sessionId,
            @PathVariable int questionNumber) {

        String question = interviewService.getQuestion(sessionId, questionNumber);
        return ResponseEntity.ok(Map.of("question", question));
    }

    // ── 3. SUBMIT an answer ────────────────────────────────────────
    // React sends the speech-to-text answer here
    // POST /api/interview/{sessionId}/answer
    // Body: { "questionNumber": 1, "question": "...", "userAnswer": "..." }
    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<InterviewAnswer> submitAnswer(
            @PathVariable Long sessionId,
            @RequestBody Map<String, Object> request) {

        int questionNumber  = (int) request.get("questionNumber");
        String question     = (String) request.get("question");
        String userAnswer   = (String) request.get("userAnswer");

        InterviewAnswer answer = interviewService
                .evaluateAndSaveAnswer(sessionId, questionNumber, question, userAnswer);

        return ResponseEntity.ok(answer);
    }

    // ── 4. COMPLETE session & get final score ──────────────────────
    // React calls this after last question is answered
    // POST /api/interview/{sessionId}/complete
    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<InterviewSession> completeSession(
            @PathVariable Long sessionId) {

        InterviewSession session = interviewService.completeSession(sessionId);
        return ResponseEntity.ok(session);
    }

    // ── 5. GET session history for a user ──────────────────────────
    // For showing past interviews
    // GET /api/interview/history/{username}
    @GetMapping("/history/{username}")
    public ResponseEntity<List<InterviewSession>> getHistory(
            @PathVariable String username) {

        List<InterviewSession> history = 
                interviewService.getUserHistory(username);

        return ResponseEntity.ok(history);
    }
}