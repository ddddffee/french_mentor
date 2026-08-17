package com.frenchmentor.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByCourseIdOrderBySortOrderAsc(Long courseId);

    long countByCourseId(Long courseId);
}
