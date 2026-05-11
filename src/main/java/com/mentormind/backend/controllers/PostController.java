package com.mentormind.backend.controllers;

import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.dtos.postDto.CommentResponseDTO;
import com.mentormind.backend.dtos.postDto.CreateCommentRequestDTO;
import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.CreatePostReportRequestDTO;
import com.mentormind.backend.entities.enums.FeedFilterTab;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostReportResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;
import com.mentormind.backend.services.PostService;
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
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    // FEATURED = destacados: feed tipo "para ti"; por ahora muestra todos los posts activos.
    // NEW = nuevos: posts activos de los ultimos 15 dias ordenados por createdAt descendente.
    // FRIENDS = amigos: posts activos de usuarios con amistad aceptada.
    public ResponseEntity<Page<PostSummaryResponseDTO>> findAllActivePosts(
            @RequestParam(defaultValue = "FEATURED") FeedFilterTab filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        int safeSize = Math.min(Math.max(size, 1), 10);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);

        return ResponseEntity.ok(
                postService.findFeedPosts(filter, userDetails.getId(), pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDTO> getPostById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @GetMapping("/author/{userId}")
    public ResponseEntity<List<PostSummaryResponseDTO>> getPostByAuthor(@PathVariable Long userId) {
        return ResponseEntity.ok(postService.getPostByAuthor(userId));
    }

    @PostMapping
    public ResponseEntity<PostResponseDTO> createPost(
            @Valid @RequestBody CreatePostRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        PostResponseDTO response = postService.createPost(request, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponseDTO> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePostRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                postService.updatePost(request, id, userDetails.getId())
        );
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponseDTO> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CreateCommentRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        CommentResponseDTO response = postService.addComment(request, id, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<Page<CommentResponseDTO>> getCommentsByPostId(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return ResponseEntity.ok(postService.getCommentsByPostId(id, pageable));
    }

    @PostMapping("/{id}/stars")
    public ResponseEntity<ApiMessageResponseDTO> addStar(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        postService.addStar(id, userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Star registrado correctamente")
        );
    }

    @DeleteMapping("/{id}/stars")
    public ResponseEntity<ApiMessageResponseDTO> removeStar(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        postService.removeStar(id, userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Star eliminado correctamente")
        );
    }

    @PostMapping("/{id}/reports")
    public ResponseEntity<PostReportResponseDTO> reportPost(
            @PathVariable Long id,
            @Valid @RequestBody CreatePostReportRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        PostReportResponseDTO response = postService.reportPost(request, id, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiMessageResponseDTO> softDelete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        postService.softDelete(id, userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Post desactivado correctamente")
        );
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiMessageResponseDTO> activatePost(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        postService.activatePost(id, userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Post activado correctamente")
        );
    }
}
