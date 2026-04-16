package com.mentormind.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/// Indica que esta clase define configuraciones de Spring (beans, etc.)
@Configuration

/// Habilita la seguridad web de Spring Security
@EnableWebSecurity
public class SecurityConfig {

    /// Bean encargado de encriptar contraseñas con el algoritmo BCrypt.
    /// Es el que se usa al guardar o verificar contraseñas de usuarios.
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;

    // Inyección por constructor (sin Lombok, sin @Autowired)
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthEntryPoint jwtAuthEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthEntryPoint = jwtAuthEntryPoint;
    }
    /// Configuración principal de la seguridad HTTP
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Desactivamos CSRF porque estamos haciendo una API stateless con JWT
                .csrf(csrf -> csrf.disable())

                // No queremos sesión HTTP, cada petición se autentica con el token
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Qué hacer cuando falta autenticación o el token es inválido
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(jwtAuthEntryPoint)
                )

                // Autorización por rutas (quién puede entrar a qué)
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas (login, register, etc.)
                        .requestMatchers("/auth/**").permitAll()

                        // Rutas solo admin
                        .requestMatchers("/users/admin/**").hasRole("ADMIN")

                        // Rutas que requieren estar autenticado
                        .requestMatchers("/users/**").authenticated()
                        .requestMatchers("/posts/**").authenticated()

                        // Cualquier otra ruta, de momento también autenticada
                        .anyRequest().authenticated()
                );

        // Registramos nuestro filtro JWT antes del filtro de autenticación por defecto
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}