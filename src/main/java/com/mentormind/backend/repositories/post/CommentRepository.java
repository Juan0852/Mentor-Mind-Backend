package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.CommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    long countByPostId(Long postId);
}
