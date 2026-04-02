package org.login.backend.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "interview_session")
public class InterviewSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Who is being interviewed (linked to your existing Login)
    private String username;

    // Interviewer choice - "MALE" or "FEMALE"
    private String interviewerGender;

    // Topic selected - "JAVA", "PYTHON", "REACT", "SPRINGBOOT", "SYSTEM_DESIGN"
    private String topic;

    // Overall score out of 100
    private Integer overallScore;

    // Strengths summary (AI generated)
    @Column(columnDefinition = "TEXT")
    private String strengths;

    // Weaknesses summary (AI generated)
    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    // Suggested topics to study (AI generated)
    @Column(columnDefinition = "TEXT")
    private String suggestedTopics;

    // Session status - "IN_PROGRESS", "COMPLETED"
    private String status;

    // When the interview started
    private LocalDateTime startedAt;

    // When the interview ended
    private LocalDateTime completedAt;
}