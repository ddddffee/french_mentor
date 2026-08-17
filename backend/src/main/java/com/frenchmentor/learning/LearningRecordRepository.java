package com.frenchmentor.learning;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningRecordRepository extends JpaRepository<LearningRecord, Long> {
    List<LearningRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<LearningRecord> findByIdAndUserId(Long id, Long userId);
    Optional<LearningRecord> findByPracticeSessionId(Long practiceSessionId);
    long countByCourseId(Long courseId);
    long countByChapterId(Long chapterId);
}
