package com.mentormind.backend.controllers;

import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.courseDto.CourseEnrollmentResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseRequestDTO;
import com.mentormind.backend.dtos.courseDto.UpdateCourseRequestDTO;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.services.CourseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<Page<CourseSummaryResponseDTO>> getCourseCatalog(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);

        return ResponseEntity.ok(courseService.getCourseCatalog(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(
            @Valid @RequestBody CreateCourseRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        CourseResponseDTO response = courseService.createCourse(request, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(courseService.updateCourse(request, id, userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiMessageResponseDTO> softDeleteCourse(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        courseService.softDeleteCourse(id, userDetails.getId());
        return ResponseEntity.ok(new ApiMessageResponseDTO("Curso desactivado correctamente"));
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<CourseEnrollmentResponseDTO> enrollInCourse(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        CourseEnrollmentResponseDTO response = courseService.enrollInCourse(id, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}/enroll")
    public ResponseEntity<ApiMessageResponseDTO> cancelEnrollment(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        courseService.cancelEnrollment(id, userDetails.getId());
        return ResponseEntity.ok(new ApiMessageResponseDTO("Inscripcion cancelada correctamente"));
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<CourseSummaryResponseDTO>> getCoursesByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(courseService.getCoursesByTeacher(teacherId));
    }

    @GetMapping("/me/enrollments")
    public ResponseEntity<List<CourseEnrollmentResponseDTO>> getMyEnrollments(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(courseService.getMyEnrollments(userDetails.getId()));
    }
}