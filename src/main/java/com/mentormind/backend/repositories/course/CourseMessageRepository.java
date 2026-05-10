package com.mentormind.backend.repositories.course;

import com.mentormind.backend.entities.course.CourseMessageEntity;
import com.mentormind.backend.entities.enums.CourseMessageState;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseMessageRepository extends JpaRepository<CourseMessageEntity, Long> {

    Page<CourseMessageEntity> findByCourseIdAndStateOrderByCreatedAtAsc(Long courseId, CourseMessageState state, Pageable pageable);

    List<CourseMessageEntity> findByCourseIdAndIsPinnedTrueAndStateOrderByCreatedAtAsc(Long courseId, CourseMessageState state);

    Optional<CourseMessageEntity> findByIdAndState(Long id, CourseMessageState state);
}