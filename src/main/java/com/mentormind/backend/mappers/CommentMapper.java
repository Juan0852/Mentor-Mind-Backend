package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.postDto.CommentResponseDTO;
import com.mentormind.backend.dtos.postDto.CreateCommentRequestDTO;
import com.mentormind.backend.entities.post.CommentEntity;
import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.user.UserEntity;

public final class CommentMapper {

    private CommentMapper() {
    }

    public static CommentEntity toEntity(CreateCommentRequestDTO dto,
                                         PostEntity post,
                                         UserEntity author) {
        CommentEntity comment = new CommentEntity();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(dto.getContent());
        return comment;
    }

    public static CommentResponseDTO toCommentResponseDTO(CommentEntity comment) {
        return new CommentResponseDTO(
                comment.getId(),
                comment.getPost().getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                UserMapper.toUserSummaryResponseDto(comment.getAuthor())
        );
    }
}
