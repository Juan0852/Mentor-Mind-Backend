package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.postDto.CreatePostRequestDto;
import com.mentormind.backend.dtos.postDto.PostResponseDto;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDto;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDto;
import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.entities.enums.State;
/*
public final class PostMapper {

    private PostMapper() {}

    // ====== CREATE REQUEST -> ENTITY ======
    // El author NO debe venir del request; lo pones tú en el service
    public static PostEntity toEntity(CreatePostRequestDto dto, UserEntity author) {
        if (dto == null || author == null) return null;

        PostEntity post = new PostEntity();
        post.setAuthor(author);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setImageUrl(dto.getImageUrl());
        post.setProgrammingLanguages(dto.getProgrammingLanguages());
        post.setState(State.ACTIVATED);
        return post;
    }

    // ====== UPDATE REQUEST -> APPLY TO EXISTING ENTITY ======
    // Ignora nulls para que sea "partial update"
    public static void applyUpdate(UpdatePostRequestDto dto, PostEntity post) {
        if (dto == null || post == null) return;

        if (dto.getTitle() != null) post.setTitle(dto.getTitle());
        if (dto.getContent() != null) post.setContent(dto.getContent());
        if (dto.getImageUrl() != null) post.setImageUrl(dto.getImageUrl());
        if (dto.getProgrammingLanguages() != null) post.setProgrammingLanguages(dto.getProgrammingLanguages());
        // Si permites cambiar state desde update (si no, quítalo)
        if (dto.getState() != null) post.setState(dto.getState());
    }

    // ====== ENTITY -> FULL RESPONSE ======
    public static PostResponseDto toResponse(PostEntity post) {
        if (post == null) return null;

        PostResponseDto dto = new PostResponseDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setImageUrl(post.getImageUrl());
        dto.setState(post.getState());
        dto.setProgrammingLanguages(post.getProgrammingLanguages());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        dto.setAuthor(UserMapper.toAuthorResponse(post.getAuthor()));
        return dto;
    }

    // ====== ENTITY -> SUMMARY RESPONSE (feed/listados) ======
    public static PostSummaryResponseDto toSummary(PostEntity post) {
        if (post == null) return null;

        PostSummaryResponseDto dto = new PostSummaryResponseDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setState(post.getState());
        dto.setCreatedAt(post.getCreatedAt());

        // excerpt (si tu DTO lo tiene; si no, quita esta parte)
        String content = post.getContent();
        if (content != null && content.length() > 120) {
            dto.setExcerpt(content.substring(0, 117) + "...");
        } else {
            dto.setExcerpt(content);
        }

        // si tu summary incluye autor (username), por ejemplo:
        if (post.getAuthor() != null) {
            dto.setAuthorUsername(post.getAuthor().getUsername());
        }

        return dto;
    }
}
*/