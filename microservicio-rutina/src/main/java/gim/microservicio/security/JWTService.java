package gim.microservicio.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;

/**
 * Valida los JWT emitidos por microservicio-persona. Ambos servicios comparten
 * el mismo secreto mediante la variable de entorno JWT_SECRET.
 */
@Service
public class JWTService {

    private final Key signKey;

    public JWTService(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "jwt.secret debe tener al menos 32 caracteres (256 bits) para validar HS256");
        }
        this.signKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String extraerEmail(String token) {
        return parsear(token).getSubject();
    }

    public Long extraerId(String token) {
        Object id = parsear(token).get("id");
        if (id instanceof Number numero) {
            return numero.longValue();
        }
        return null;
    }

    public String extraerRol(String token) {
        Object rol = parsear(token).get("rol");
        return rol == null ? "USER" : rol.toString();
    }

    public boolean validarToken(String token) {
        try {
            parsear(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parsear(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
