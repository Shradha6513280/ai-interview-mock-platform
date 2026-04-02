package org.login.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.login.backend.Entity.InterviewAnswer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    // Add this to your application.properties:
    // anthropic.api.key=your_api_key_here
    @Value("${anthropic.api.key}")
    private String apiKey;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://api.anthropic.com")
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ── EVALUATE a single answer ──────────────────────────────────
    public Map<String, Object> evaluateAnswer(String question, 
                                               String userAnswer, 
                                               String topic) {
    	String prompt = String.format("""
    	        You are a very strict senior technical interviewer at a top tech company.
    	        You only give high scores for technically correct and detailed answers.
    	        
    	        Topic: %s
    	        Question: %s
    	        Candidate Answer: %s
    	        
    	        Scoring Rules (follow strictly):
    	        - Score 0 to 10   → Answer is completely wrong, irrelevant, or nonsense (like food names, random words, jokes)
    	        - Score 11 to 40  → Answer shows very little understanding, mostly wrong
    	        - Score 41 to 60  → Answer is partially correct but missing key points
    	        - Score 61 to 80  → Answer is mostly correct with minor gaps
    	        - Score 81 to 100 → Answer is accurate, detailed, and complete
    	        
    	        IMPORTANT RULES:
    	        - If the answer has nothing to do with the question, score must be between 0 and 5.
    	        - If the answer is a food item, random word, or completely off-topic, score must be 0.
    	        - Never give more than 10 to a nonsense or irrelevant answer.
    	        - Be harsh and realistic. Do not be generous.
    	        
    	        Respond ONLY in this JSON format, no extra text:
    	        {
    	          "score": <integer 0 to 100>,
    	          "feedback": "<2-3 sentence honest feedback explaining the score>"
    	        }
    	        """, topic, question, userAnswer);

        String responseText = callClaudeAPI(prompt);

        try {
            JsonNode json = objectMapper.readTree(responseText);
            Map<String, Object> result = new HashMap<>();
            result.put("score", json.get("score").asInt());
            result.put("feedback", json.get("feedback").asText());
            return result;
        } catch (Exception e) {
            // Fallback if parsing fails
            return Map.of("score", 50, "feedback", "Could not evaluate answer.");
        }
    }

    // ── GENERATE final report after all questions ─────────────────
    public Map<String, String> generateFinalReport(List<InterviewAnswer> answers, 
                                                    String topic) {
        StringBuilder answersText = new StringBuilder();
        for (InterviewAnswer a : answers) {
            answersText.append(String.format(
                "Q%d: %s\nAnswer: %s\nScore: %d\n\n",
                a.getQuestionNumber(),
                a.getQuestion(),
                a.getUserAnswer(),
                a.getAnswerScore()
            ));
        }

        String prompt = String.format("""
                You are a senior technical interviewer.
                Topic: %s
                
                Here are all the candidate's answers:
                %s
                
                Respond ONLY in this JSON format, no extra text:
                {
                  "strengths": "<what the candidate did well overall>",
                  "weaknesses": "<where the candidate struggled>",
                  "suggestedTopics": "<comma separated list of topics to study>"
                }
                """, topic, answersText);

        String responseText = callClaudeAPI(prompt);

        try {
            JsonNode json = objectMapper.readTree(responseText);
            return Map.of(
                "strengths",       json.get("strengths").asText(),
                "weaknesses",      json.get("weaknesses").asText(),
                "suggestedTopics", json.get("suggestedTopics").asText()
            );
        } catch (Exception e) {
            return Map.of(
                "strengths",       "Could not generate report.",
                "weaknesses",      "Could not generate report.",
                "suggestedTopics", "Please retry."
            );
        }
    }

    // ── INTERNAL: call Claude API ─────────────────────────────────
    private String callClaudeAPI(String prompt) {
        try {
            String requestBody = String.format("""
                    {
                      "model": "claude-sonnet-4-20250514",
                      "max_tokens": 1024,
                      "messages": [
                        { "role": "user", "content": "%s" }
                      ]
                    }
                    """, prompt.replace("\"", "\\\"")
                               .replace("\n", "\\n"));

            String response = webClient.post()
                    .uri("/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Extract text from Claude response
            JsonNode root = objectMapper.readTree(response);
            return root.path("content")
                       .get(0)
                       .path("text")
                       .asText();

        } catch (Exception e) {
            return "{}";
        }
    }
}