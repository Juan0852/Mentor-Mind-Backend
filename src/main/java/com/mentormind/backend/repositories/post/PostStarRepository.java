package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.PostStarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostStarRepository extends JpaRepository<PostStarEntity, Long> {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);
}
