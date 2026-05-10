package com.mentormind.backend.controllers;

import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.courseDto.CourseMessageResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseMessageRequestDTO;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.services.CourseMessageService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/courses/{courseId}/messages")
public class CourseMessageController {

    private final CourseMessageService courseMessageService;

    public CourseMessageController(CourseMessageService courseMessageService) {
        this.courseMessageService = courseMessageService;
    }

    @GetMapping
    public ResponseEntity<Page<CourseMessageResponseDTO>> getMessagesByCourse(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);

        return ResponseEntity.ok(courseMessageService.getMessagesByCourse(courseId, userDetails.getId(), pageable));
    }

    @PostMapping
    public ResponseEntity<CourseMessageResponseDTO> sendMessage(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateCourseMessageRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        CourseMessageResponseDTO response = courseMessageService.sendMessage(courseId, userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<ApiMessageResponseDTO> deleteMessage(
            @PathVariable Long courseId,
            @PathVariable Long messageId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        courseMessageService.deleteMessage(courseId, messageId, userDetails.getId());
        return ResponseEntity.ok(new ApiMessageResponseDTO("Mensaje eliminado correctamente"));
    }

    @PatchMapping("/{messageId}/pin")
    public ResponseEntity<CourseMessageResponseDTO> togglePinMessage(
            @PathVariable Long courseId,
            @PathVariable Long messageId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(courseMessageService.togglePinMessage(courseId, messageId, userDetails.getId()));
    }

    @GetMapping("/pinned")
    public ResponseEntity<List<CourseMessageResponseDTO>> getPinnedMessages(
            @PathVariable Long courseId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(courseMessageService.getPinnedMessages(courseId, userDetails.getId()));
    }
}