package com.mentormind.backend.repositories;

import com.mentormind.backend.entities.enums.FriendshipStatus;
import com.mentormind.backend.entities.user.FriendshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<FriendshipEntity, Long> {

    @Query("""
            SELECT f
            FROM FriendshipEntity f
            WHERE (
                    f.requester.id = :firstUserId
                    AND f.addressee.id = :secondUserId
                  )
               OR (
                    f.requester.id = :secondUserId
                    AND f.addressee.id = :firstUserId
                  )
            """)
    Optional<FriendshipEntity> findBetweenUsers(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId
    );

    List<FriendshipEntity> findByAddresseeIdAndStatus(Long addresseeId, FriendshipStatus status);

    @Query("""
            SELECT f
            FROM FriendshipEntity f
            WHERE f.status = :status
              AND (
                    f.requester.id = :userId
                    OR f.addressee.id = :userId
                  )
            """)
    List<FriendshipEntity> findByUserIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") FriendshipStatus status
    );
    @Query("""
            SELECT COUNT(f)
            FROM FriendshipEntity f
            WHERE f.status = :status
              AND (f.requester.id = :userId OR f.addressee.id = :userId)
            """)
    Long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") FriendshipStatus status);
}
