package org.login.backend.service;

import org.login.backend.Entity.InterviewAnswer;
import org.login.backend.Entity.InterviewSession;
import org.login.backend.Repository.InterviewAnswerRepository;
import org.login.backend.Repository.InterviewSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class InterviewService {

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private InterviewAnswerRepository answerRepository;

    @Autowired
    private AIService aiService;

    // Question bank per topic
    private static final Map<String, List<String>> QUESTIONS = Map.of(

        "JAVA", List.of(
            "Explain the difference between Abstract class and Interface in Java.",
            "What is the difference between HashMap and HashTable?",
            "Explain JVM, JDK, and JRE. How are they different?",
            "What is multithreading in Java? Explain with an example.",
            "What are Java 8 Stream API features? Give an example."
        ),

        "PYTHON", List.of(
            "What is the difference between a list and a tuple in Python?",
            "Explain decorators in Python with an example.",
            "What is the GIL (Global Interpreter Lock) in Python?",
            "How does memory management work in Python?",
            "Explain the difference between deep copy and shallow copy."
        ),

        "REACT", List.of(
            "Explain the difference between props and state in React.",
            "What is the Virtual DOM and how does it work?",
            "Explain useEffect hook and when you would use it.",
            "What is the difference between controlled and uncontrolled components?",
            "How does React Context API work? When would you use it over Redux?"
        ),

        "SPRINGBOOT", List.of(
            "What is Spring Boot auto-configuration? How does it work?",
            "Explain the difference between @Component, @Service, and @Repository.",
            "What is dependency injection? How does Spring implement it?",
            "Explain Spring Boot actuator and its use cases.",
            "What is the difference between @RestController and @Controller?"
        ),

        "SYSTEM_DESIGN", List.of(
            "Design a URL shortener like bit.ly. Walk me through your approach.",
            "How would you design a notification system for millions of users?",
            "Explain CAP theorem and how it applies to distributed systems.",
            "How would you design a rate limiter for an API gateway?",
            "Design a real-time chat application. What tech stack would you use and why?"
        )
    );

    // ── 1. START SESSION ──────────────────────────────────────────
    public InterviewSession startSession(String username, 
                                          String gender, 
                                          String topic) {
        InterviewSession session = new InterviewSession();
        session.setUsername(username);
        session.setInterviewerGender(gender);
        session.setTopic(topic.toUpperCase());
        session.setStatus("IN_PROGRESS");
        session.setStartedAt(LocalDateTime.now());

        return sessionRepository.save(session);
    }

    // ── 2. GET QUESTION by number ─────────────────────────────────
    public String getQuestion(Long sessionId, int questionNumber) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<String> topicQuestions = QUESTIONS.get(session.getTopic());

        // questionNumber starts from 1, list index from 0
        if (questionNumber < 1 || questionNumber > topicQuestions.size()) {
            throw new RuntimeException("Invalid question number");
        }

        return topicQuestions.get(questionNumber - 1);
    }

    // ── 3. EVALUATE ANSWER & SAVE ─────────────────────────────────
    public InterviewAnswer evaluateAndSaveAnswer(Long sessionId,
                                                  int questionNumber,
                                                  String question,
                                                  String userAnswer) {

        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Call AI to evaluate the answer
        Map<String, Object> evaluation = 
                aiService.evaluateAnswer(question, userAnswer, session.getTopic());

        // Build and save the answer entity
        InterviewAnswer answer = new InterviewAnswer();
        answer.setSession(session);
        answer.setQuestionNumber(questionNumber);
        answer.setQuestion(question);
        answer.setUserAnswer(userAnswer);
        answer.setAnswerScore((Integer) evaluation.get("score"));
        answer.setAiFeedback((String) evaluation.get("feedback"));

        return answerRepository.save(answer);
    }

    // ── 4. COMPLETE SESSION ───────────────────────────────────────
    public InterviewSession completeSession(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Get all answers for this session
        List<InterviewAnswer> answers = 
                answerRepository.findBySessionIdOrderByQuestionNumber(sessionId);

        // Calculate average score
        int totalScore = answers.stream()
                .mapToInt(InterviewAnswer::getAnswerScore)
                .sum();
        int avgScore = answers.isEmpty() ? 0 : totalScore / answers.size();

        // Ask AI for final report summary
        Map<String, String> report = 
                aiService.generateFinalReport(answers, session.getTopic());

        // Update session
        session.setOverallScore(avgScore);
        session.setStrengths(report.get("strengths"));
        session.setWeaknesses(report.get("weaknesses"));
        session.setSuggestedTopics(report.get("suggestedTopics"));
        session.setStatus("COMPLETED");
        session.setCompletedAt(LocalDateTime.now());

        return sessionRepository.save(session);
    }

    // ── 5. GET USER HISTORY ───────────────────────────────────────
    public List<InterviewSession> getUserHistory(String username) {
        return sessionRepository.findByUsernameAndStatus(username, "COMPLETED");
    }
}