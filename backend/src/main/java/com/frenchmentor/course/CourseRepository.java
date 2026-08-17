package com.frenchmentor.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatusOrderByTitleAsc(CourseStatus status);

    List<Course> findAllByOrderByTitleAsc();

    boolean existsByCodeIgnoreCase(String code);
}
