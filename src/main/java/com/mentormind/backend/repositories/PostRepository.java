package com.mentormind.backend.repositories;

import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.enums.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long> {

    // Buscar por ID del autor y que el estado coincida con el valor de 'Activo' (State)
    List<PostEntity> findByAuthorIdAndState(Long authorId, State state);

    // Devuelve solo posts con el estado indicado
    List<PostEntity> findByState(State state);

    // Buscar por ID y que el estado coincida con el valor de 'Activo' (State)
    Optional<PostEntity> findByIdAndState(Long id, State state);

}
