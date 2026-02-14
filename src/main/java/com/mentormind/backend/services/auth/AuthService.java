package com.mentormind.backend.services.auth;

import com.mentormind.backend.dtos.auth.LoginUserRequestDTO;
import com.mentormind.backend.dtos.auth.LoginUserResponseDTO;
import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.mappers.AuthMapper;
import com.mentormind.backend.mappers.UserMapper;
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

    public RegisterUserResponseDTO registerAndLogin(RegisterUserRequestDTO dto) {

        // 1) Encriptamos la clave
        String hash = passwordEncoder.encode(dto.getPassword());

        // 2) DTO -> Entity (solo mapeo, sin negocio)
        UserEntity user = AuthMapper.toEntity(dto, hash);

        // 3) Lógica de negocio / valores por defecto (AQUÍ)
        user.setPuntuation(0);
        user.setMedal(null); // o una medal inicial si la tienes
        user.setState(State.ACTIVATED);

        // 4) Guardamos
        UserEntity savedUser = userRepository.save(user);

        // 5) Token
        String token = jwtUtil.generateToken(savedUser.getEmail());

        // 6) Respuesta
        return AuthMapper.toResponseDTO(savedUser, token, "Usuario registrado con éxito");
    }


    public LoginUserResponseDTO login(LoginUserRequestDTO request) {

        // 1. Buscar usuario por email
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        // 2. Comprobar contraseña
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword_hash())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        // 3. Generar token
        String token = jwtUtil.generateToken(user.getEmail());

        // 4. Crear el summary del usuario
        UserSummaryResponseDTO userSummary = UserMapper.toUserSummaryResponseDto(user);

        // 5. Devolver respuesta de login
        return new LoginUserResponseDTO(
                token,
                "Login exitoso",
                userSummary
        );
    }
}