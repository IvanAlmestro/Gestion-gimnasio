package gim.microservicio.security;

import gim.microservicio.entity.Persona;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JWTService {

    private final Key signKey;
    private final long expirationMs;

    public JWTService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:3600000}") long expirationMs) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "jwt.secret debe tener al menos 32 caracteres (256 bits) para firmar con HS256");
        }
        this.signKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generarToken(Persona persona) {
        Date ahora = new Date();
        return Jwts.builder()
                .setSubject(persona.getEmail())
                .claim("id", persona.getId())
                .claim("rol", persona.getRol() == null ? "USER" : persona.getRol())
                .setIssuedAt(ahora)
                .setExpiration(new Date(ahora.getTime() + expirationMs))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();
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
