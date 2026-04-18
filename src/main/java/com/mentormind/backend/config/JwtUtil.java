package com.mentormind.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expirationTime;

    public JwtUtil(@Value("${jwt.secret}") String secretKey,
                   @Value("${jwt.expiration-ms}") long expirationTime) {
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.expirationTime = expirationTime;
    }

    /// Genera un token JWT para un usuario autenticado
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)        /// Email del usuario (identificador principal)
                .setIssuedAt(new Date())  /// Fecha de creación del token
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) /// Fecha de expiración
                .signWith(signingKey, SignatureAlgorithm.HS256) /// Firma criptográfica con clave secreta
                .compact();  /// Construye y devuelve el token como String
    }

    /// Extrae el email (subject) almacenado en el token
    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    /// Extrae todos los claims (datos) del token parseándolo y verificando la firma
    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)  /// Verifica que la firma sea válida con nuestra clave
                .build()
                .parseClaimsJws(token)      /// Parsea el token
                .getBody();                 /// Obtiene los claims (datos internos)
    }

    /// Valida si el token es correcto: email coincide y no ha expirado
    public boolean validateToken(String token, String email) {
        return (extractEmail(token).equals(email) && !isTokenExpired(token));
    }

    /// Verifica si el token ha expirado comparando fecha de expiración con fecha actual
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    public String extractUsername(String token) {
        return extractEmail(token);
    }
}
