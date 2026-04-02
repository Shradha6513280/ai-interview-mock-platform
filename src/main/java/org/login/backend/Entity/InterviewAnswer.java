package org.login.backend.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "interview_answer")
public class InterviewAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to the session
    @ManyToOne
    @JoinColumn(name = "session_id")
    private InterviewSession session;

    // Question number (1, 2, 3...)
    private Integer questionNumber;

    @Column(columnDefinition = "TEXT")
    private String question;

    // What user spoke (speech to text)
    @Column(columnDefinition = "TEXT")
    private String userAnswer;

    // Score for this specific answer (0-100)
    private Integer answerScore;

    // AI feedback for this answer
    @Column(columnDefinition = "TEXT")
    private String aiFeedback;
}


