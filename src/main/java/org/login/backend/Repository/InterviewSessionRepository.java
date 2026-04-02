package org.login.backend.Repository;

import org.login.backend.Entity.InterviewSession;
import org.login.backend.Entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewSessionRepository 
        extends JpaRepository<InterviewSession, Long> {

    // Get all sessions for a specific user
    List<InterviewSession> findByUsername(String username);

    // Get all completed sessions for a user
    List<InterviewSession> findByUsernameAndStatus(String username, String status);

    // Get sessions by topic
    List<InterviewSession> findByUsernameAndTopic(String username, String topic);
}