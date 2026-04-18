package com.mentormind.backend.repositories;

import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // Buscar un usuario por username
    Optional<UserEntity> findByUsername(String username);

    // Devuelve solo usuarios con el estado indicado
    List<UserEntity> findAllByState(State state);

    // Buscar por Id y por estado para el softdelete
    Optional<UserEntity> findByIdAndState(Long id, State state);

    /// Busca usuario por email IGNORANDO mayúsculas/minúsculas
    /// Se usa en login y en JwtAuthenticationFilter
    /// Permite encontrar el usuario aunque el JWT tenga el email en diferente capitalización
    @Query("SELECT u FROM UserEntity u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<UserEntity> findByEmail(@Param("email") String email);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);
}