package com.frenchmentor.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgePointRepository extends JpaRepository<KnowledgePoint, Long> {
    List<KnowledgePoint> findByChapterIdOrderByCodeAsc(Long chapterId);

    long countByChapterId(Long chapterId);

    boolean existsByChapterIdAndCodeIgnoreCase(Long chapterId, String code);
}
