package gestion.gim.apigateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Set;

/**
 * Rechaza en el borde las peticiones sin un JWT válido. Los servicios de
 * persona y rutina vuelven a validar el token (defensa en profundidad).
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Set<String> RUTAS_PUBLICAS = Set.of(
            "/personas/login",
            "/personas/register",
            "/error"
    );

    private final Key signKey;
    private final String frontendOrigin;

    public JwtAuthFilter(
            @Value("${jwt.secret}") String secret,
            @Value("${frontend.origin:http://localhost:5173}") String frontendOrigin) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "jwt.secret debe tener al menos 32 caracteres (256 bits) para validar HS256");
        }
        this.signKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return RUTAS_PUBLICAS.contains(path) || path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            rechazar(request, response);
            return;
        }

        try {
            Jwts.parserBuilder()
                    .setSigningKey(signKey)
                    .build()
                    .parseClaimsJws(authHeader.substring(7));
        } catch (Exception e) {
            rechazar(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void rechazar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        GatewayErrorWriter.escribir(
                request,
                response,
                frontendOrigin,
                HttpServletResponse.SC_UNAUTHORIZED,
                "UNAUTHORIZED",
                "No autenticado");
    }
}
