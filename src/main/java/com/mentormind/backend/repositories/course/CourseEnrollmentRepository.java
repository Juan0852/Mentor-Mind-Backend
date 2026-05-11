package com.mentormind.backend.repositories.course;

import com.mentormind.backend.entities.course.CourseEnrollmentEntity;
import com.mentormind.backend.entities.enums.CourseEnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollmentEntity, Long> {

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    Long countByCourseId(Long courseId);

    boolean existsByStudentIdAndStatus(Long studentId, CourseEnrollmentStatus status);

    List<CourseEnrollmentEntity> findByCourseIdAndStatus(Long courseId, CourseEnrollmentStatus status);

    List<CourseEnrollmentEntity> findByStudentIdAndStatus(Long studentId, CourseEnrollmentStatus status);
}