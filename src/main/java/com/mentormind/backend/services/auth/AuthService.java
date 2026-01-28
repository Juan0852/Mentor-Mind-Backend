package com.mentormind.backend.services.auth;

import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.mappers.AuthMapper;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public RegisterUserResponseDTO register(RegisterUserRequestDTO dto) {
        // 1. Encriptamos la clave
        String hash = passwordEncoder.encode(dto.getPassword());

        // 2. Usamos tu MAPPER para crear la entidad (Limpio y elegante)
        UserEntity user = AuthMapper.toEntity(dto, hash);

        // 3. Guardamos
        UserEntity savedUser = userRepository.save(user);

        // 4. Generamos el token con el metodo que teniamos hecho
        String token = jwtUtil.generateToken(savedUser.getEmail());

        // 5. Mapeamos a respuesta
        return AuthMapper.toResponseDTO(savedUser,token, "Usuario Registrado con exito");
    }

    public boolean login(String email, String rawPassword) {
        return userRepository.findByEmail(email)
                .map(user -> passwordEncoder.matches(rawPassword, user.getPassword_hash()))
                .orElse(false);
    }
}