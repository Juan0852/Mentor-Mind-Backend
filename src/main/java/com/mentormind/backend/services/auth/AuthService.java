package com.mentormind.backend.services.auth;

import com.mentormind.backend.dtos.auth.LoginUserRequestDTO;
import com.mentormind.backend.dtos.auth.LoginUserResponseDTO;
import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.InvalidCredentialsException;
import com.mentormind.backend.mappers.AuthMapper;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.config.JwtUtil;
import com.mentormind.backend.services.UserProgressService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserProgressService userProgressService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       UserProgressService userProgressService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.userProgressService = userProgressService;
    }

    public RegisterUserResponseDTO registerAndLogin(RegisterUserRequestDTO dto) {

        // 1) Encriptamos la clave
        String hash = passwordEncoder.encode(dto.getPassword());

        // 2) DTO -> Entity (solo mapeo, sin negocio)
        UserEntity user = AuthMapper.toEntity(dto, hash);

        // 3) Lógica de negocio / valores por defecto (AQUÍ)
        if (user.getRol() == null) {
            user.setRol(com.mentormind.backend.entities.enums.Rol.STUDENT);
        }
        userProgressService.initializeProgress(user);
        user.setState(State.ACTIVATED);

        // 4) Guardamos
        UserEntity savedUser = userRepository.save(user);

        // 5) Token
        String token = jwtUtil.generateToken(savedUser.getEmail());

        // 6) Respuesta
        return AuthMapper.toResponseDTO(savedUser, token);
    }


    public LoginUserResponseDTO login(LoginUserRequestDTO request) {

        // 1. Buscar usuario por email
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));

        // 2. Verificar que esté ACTIVO
        if (user.getState() != State.ACTIVATED) {
            throw new InvalidCredentialsException("Credenciales inválidas");
        }

        // 3. Comprobar contraseña
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword_hash())) {
            throw new InvalidCredentialsException("Credenciales inválidas");
        }

        // 4. Generar token
        String token = jwtUtil.generateToken(user.getEmail());

        // 5. Devolver respuesta de login
        return AuthMapper.toLoginResponseDTO(user, token);
    }
}
