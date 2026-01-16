package com.mentormind.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();



    /// Listar solo Usuarios Activos
    @Override
    public List<UserDTO> mostrarUsuariosActivos() {

        // Solo usuarios activos
        return repo.findByState(State.ACTIVATED)
                .stream()
                .map(Mappers::toDTO)
                .toList();
    }

    /// Crear un Usuario
    @Override
    public UserDTO crearUsuario(UserDTO userDTO) {
        var user = UserEntity.builder().
                username(userDTO.getUsername())
                .rol(Rol.STUDENT)
                .puntuation(0)
                .state(State.ACTIVATED)
                .medal(Medal.BRONCE)
                .email(userDTO.getEmail())
                /// TODO Acordarse de pasar la encriptada
                .password_hash(userDTO.getPassword_hash())
                .build();
        return Mappers.toDTO(repo.save(user));
    }

    /// Actualizar un Usuario
    @Override
    public UserDTO actualizarUsuario(Long id, UserDTO userDTO) {
        UserEntity user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        user.setUsername(userDTO.getUsername());


        return Mappers.toDTO(repo.save(user));

    }

    /// "Eliminar" un Usuario (simplemente se hace un softDelete actualiza por asi decirlo el estado)
    @Override
    public void eliminarUsuario(Long id) {
        UserEntity user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado o eliminado"));

        /// TODO Recordar cambiar esto por Los dtos LoginRequest y respones de entrada y salida
        user.deactivate();

        repo.save(user);
    }

    /// opcional para reactivar usuario (TODO PONERLO EN EL CONTROLLER)
    public void activarUsuario(Long id) {
        UserEntity user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        user.activate();
        repo.save(user);
    }

    /// Buscar usuario por email EXACTO (case-sensitive)
    /// Para login: el usuario debe escribir el email EXACTAMENTE como lo registró
    /// Si se registró como "Alex@Test.COM", debe hacer login con "Alex@Test.COM" (no "alex@test.com")
    public Optional<UserEntity> findByEmail(String email) {
        return repo.findByEmail(email);  // Case-sensitive (exacto)
    }
}