package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.post.PostEntity;

public final class PostMapper {

    private PostMapper() {
    }

    public static PostEntity toEntity(CreatePostRequestDTO dto) {

        PostEntity post = new PostEntity();

        post.setPostType(dto.getPostType());
        post.setTitle(dto.getTitle());
        post.setCategory(dto.getCategory());
        post.setImageUrl(dto.getImageUrl());
        post.setPrice(dto.getPrice());
        post.setDescription(dto.getDescription());

        return post;
    }

    public static void updateEntityFromDTO(UpdatePostRequestDTO dto, PostEntity post) {

        if (dto.getPostType() != null) post.setPostType(dto.getPostType());
        if (dto.getTitle() != null) post.setTitle(dto.getTitle());
        if (dto.getCategory() != null) post.setCategory(dto.getCategory());
        if (dto.getImageUrl() != null) post.setImageUrl(dto.getImageUrl());
        if (dto.getPrice() != null) post.setPrice(dto.getPrice());
        if (dto.getDescription() != null) post.setDescription(dto.getDescription());
    }

    public static PostResponseDTO toPostResponseDTO(PostEntity post, Long commentCount, Long starCount, CourseSummaryResponseDTO course) {

        UserSummaryResponseDTO authorDTO = UserMapper.toUserSummaryResponseDto(post.getAuthor());

        return new PostResponseDTO(
                post.getId(),
                post.getPostType(),
                post.getTitle(),
                post.getCategory(),
                post.getImageUrl(),
                post.getPrice(),
                post.getDescription(),
                commentCount,
                starCount,
                post.getCreatedAt(),
                post.getUpdatedAt(),
                authorDTO,
                course
        );
    }

    public static PostSummaryResponseDTO toPostSummaryResponseDTO(PostEntity post, Long commentCount, Long starCount, CourseSummaryResponseDTO course) {

        return new PostSummaryResponseDTO(
                post.getId(),
                post.getPostType(),
                post.getTitle(),
                post.getCategory(),
                post.getImageUrl(),
                post.getPrice(),
                post.getDescription(),
                commentCount,
                starCount,
                post.getCreatedAt(),
                UserMapper.toUserSummaryResponseDto(post.getAuthor()),
                course
        );
    }

}
