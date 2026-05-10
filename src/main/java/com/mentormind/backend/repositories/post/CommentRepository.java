package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.CommentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    long countByPostId(Long postId);

    Page<CommentEntity> findByPostIdOrderByCreatedAtAsc(Long postId, Pageable pageable);
}
