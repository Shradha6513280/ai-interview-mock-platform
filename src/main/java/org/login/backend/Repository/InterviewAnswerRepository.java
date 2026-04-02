package org.login.backend.Repository;

import org.login.backend.Entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewAnswerRepository 
        extends JpaRepository<InterviewAnswer, Long> {

    // Get all answers for a specific session
    List<InterviewAnswer> findBySessionId(Long sessionId);

    // Get answers ordered by question number
    List<InterviewAnswer> findBySessionIdOrderByQuestionNumber(Long sessionId);
}