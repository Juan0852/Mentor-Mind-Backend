package com.mentormind.backend.repositories;

import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.enums.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface PostRepository extends JpaRepository<PostEntity, Long> {

    // Buscar por ID del autor y que el estado coincida con el valor de 'Activo' o 'Desactivado' (State)
    List<PostEntity> findByAuthorIdAndState(Long authorId, State state);

    // Devuelve solo posts con el estado indicado
    List<PostEntity> findByState(State state);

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
}