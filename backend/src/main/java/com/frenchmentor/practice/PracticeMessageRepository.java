package com.frenchmentor.practice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PracticeMessageRepository extends JpaRepository<PracticeMessage, Long> {
    List<PracticeMessage> findByPracticeSessionIdOrderByCreatedAtAsc(Long practiceSessionId);
}
