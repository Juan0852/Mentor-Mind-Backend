package com.mentormind.backend.config;

import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException, ServletException {

        // Construimos el cuerpo de la respuesta
        ApiMessageResponseDTO body =
                new ApiMessageResponseDTO("No autorizado. Token inválido o ausente.");

        // Seteamos status HTTP 401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Indicamos que devolvemos JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Convertimos el objeto a JSON
        String jsonResponse = objectMapper.writeValueAsString(body);

        // Escribimos el JSON en el response
        response.getWriter().write(jsonResponse);
    }
}