package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.PostReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostReportRepository extends JpaRepository<PostReportEntity, Long> {

    boolean existsByPostIdAndReporterId(Long postId, Long reporterId);
}
