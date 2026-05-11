package com.mentormind.backend.repositories.post;

import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.enums.FriendshipStatus;
import com.mentormind.backend.entities.enums.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;


public interface PostRepository extends JpaRepository<PostEntity, Long> {

    // Buscar por ID del autor y que el estado coincida con el valor de 'Activo' o 'Desactivado' (State)
    List<PostEntity> findByAuthorIdAndState(Long authorId, State state);

    // Devuelve solo posts con el estado indicado
    List<PostEntity> findByState(State state);

    // Devuelve posts con el estado indicado aplicando paginacion para feeds/listados.
    Page<PostEntity> findByState(State state, Pageable pageable);

    // Devuelve posts nuevos de los ultimos dias ordenados por fecha de creacion.
    Page<PostEntity> findByStateAndCreatedAtAfterOrderByCreatedAtDesc(
            State state,
            LocalDateTime createdAt,
            Pageable pageable
    );

    // Devuelve posts de autores que tienen amistad aceptada con el usuario autenticado.
    @Query("""
            SELECT p
            FROM PostEntity p
            WHERE p.state = :state
              AND EXISTS (
                  SELECT f.id
                  FROM FriendshipEntity f
                  WHERE f.status = :status
                    AND (
                        (f.requester.id = :userId AND f.addressee.id = p.author.id)
                        OR
                        (f.addressee.id = :userId AND f.requester.id = p.author.id)
                    )
              )
            ORDER BY p.createdAt DESC
            """)
    Page<PostEntity> findFriendFeedPosts(
            @Param("userId") Long userId,
            @Param("state") State state,
            @Param("status") FriendshipStatus status,
            Pageable pageable
    );

    // Busca por ID del Post y que el estado coincida con el valor de 'Activo' o 'Desactivado' (State)
    Optional<PostEntity> findByIdAndState(Long id, State state);

    // Este metodo hace un UPDATE directo en base de datos para todos los posts de un usuario.
    @Modifying
    @Query("""
            UPDATE PostEntity p
            SET p.state = com.mentormind.backend.entities.enums.State.DESACTIVATED
            WHERE p.author.id = :userId
            """)
    void softDeleteByAuthorId(@Param("userId") Long userId);

    Long countByAuthorId(Long authorId);

    Long countByAuthorIdAndState(Long authorId, State state);

    Long countByAuthorIdAndCategoryAndState(Long authorId, com.mentormind.backend.entities.enums.PostCategory category, State state);
}
