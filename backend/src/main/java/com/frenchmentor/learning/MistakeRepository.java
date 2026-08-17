package com.frenchmentor.learning;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MistakeRepository extends JpaRepository<Mistake, Long> {
    List<Mistake> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Mistake> findByLearningRecordIdOrderByCreatedAtAsc(Long learningRecordId);
    long countByKnowledgePointId(Long knowledgePointId);
}
