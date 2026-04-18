package com.mentormind.backend.config;


import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {


    private final JwtUtil jwtUtil;

    private final UserRepository userRepository;


    /// Constructor para inyectar dependencias
    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    /// Metodo principal que se ejecuta en cada peticion Http
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Obtener el header Authorization de la petición HTTP
        String authHeader = request.getHeader("Authorization");

        // 2. Verificar que el header exista y tenga el formato correcto: "Bearer <token>"
        // Si no existe o no empieza con "Bearer ", dejamos continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraer el token quitando el prefijo "Bearer "
        String token = authHeader.substring(7);

        try {

            // 4. Extraer el email (o username) desde el token
            // Este méthod normalmente valida la estructura básica del JWT
            String email = jwtUtil.extractEmail(token);

            // Si no se pudo extraer el email, continuamos sin autenticar
            if (email == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // 5. Solo intentamos autenticar si todavía no hay autenticación
            // en el SecurityContext (evita sobreescritura)
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Buscar el usuario en la base de datos por email
                Optional<UserEntity> userOpt = userRepository.findByEmail(email);

                // Si el usuario no existe, continuamos sin autenticar
                if (userOpt.isEmpty()) {
                    filterChain.doFilter(request, response);
                    return;
                }

                UserEntity userEntity = userOpt.get();

                // 7. Validar el token:
                // - Firma válida
                // - No expirado
                // - Coincide con el email del usuario cargado desde base de datos
                boolean isValid = jwtUtil.validateToken(token, userEntity.getEmail());

                if (!isValid || userEntity.getState() != State.ACTIVATED) {
                    filterChain.doFilter(request, response);
                    return;
                }

                // 8. Adaptar nuestro UserEntity al modelo de Spring Security
                CustomUserDetails customUserDetails =
                        new CustomUserDetails(userEntity);

                // 9. Crear el objeto de autenticación
                // principal: CustomUserDetails
                // credentials: null (ya no se necesita password aquí)
                // authorities: roles/permisos del usuario
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                customUserDetails,
                                null,
                                customUserDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 10. Registrar la autenticación en el contexto de seguridad
                // A partir de aquí, Spring considera autenticado al usuario
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        } catch (Exception e) {
            // 11. Si ocurre cualquier excepción (token inválido, expirado, mal formado),
            // no autenticamos al usuario y dejamos continuar.
            // Si la ruta requiere autenticación, SecurityConfig + JwtAuthEntryPoint
            // devolverán automáticamente 401.
            SecurityContextHolder.clearContext();
        }

        // 12. Continuar con la cadena de filtros.
        // Es obligatorio llamar siempre a doFilter.
        filterChain.doFilter(request, response);
    }
}
