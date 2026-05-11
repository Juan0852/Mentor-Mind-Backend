package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.PostStarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostStarRepository extends JpaRepository<PostStarEntity, Long> {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);

    Optional<PostStarEntity> findByPostIdAndUserId(Long postId, Long userId);

    @Query("SELECT COUNT(s) FROM PostStarEntity s JOIN s.post p WHERE p.author.id = :authorId")
    long countByPostAuthorId(@Param("authorId") Long authorId);
}
