package com.mentormind.backend.repositories.course;

import com.mentormind.backend.entities.course.CourseClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseClassRepository extends JpaRepository<CourseClassEntity, Long> {

    List<CourseClassEntity> findByCourseIdOrderByOrderIndexAsc(Long courseId);
}