package com.mentormind.backend.repositories.course;

import com.mentormind.backend.entities.course.CourseEntity;
import com.mentormind.backend.entities.enums.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<CourseEntity, Long> {

    Page<CourseEntity> findByState(State state, Pageable pageable);

    Optional<CourseEntity> findByIdAndState(Long id, State state);

    Page<CourseEntity> findByTeacherIdAndState(Long teacherId, State state, Pageable pageable);

    boolean existsByTeacherIdAndState(Long teacherId, State state);

    Long countByTeacherIdAndState(Long teacherId, State state);
}