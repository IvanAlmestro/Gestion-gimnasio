package gestion.gim.apigateway;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Límite de peticiones por IP con ventana fija de un minuto. Se aplica en el
 * borde, antes de validar el JWT, y da un límite más estricto a login/registro
 * para frenar ataques de fuerza bruta.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long VENTANA_MS = 60_000;
    private static final int MAX_IPS_EN_MEMORIA = 10_000;

    private record Ventana(long inicio, AtomicInteger cuenta) {
    }

    private final int limiteGeneral;
    private final int limiteAutenticacion;
    private final String frontendOrigin;

    private final Map<String, Ventana> generales = new ConcurrentHashMap<>();
    private final Map<String, Ventana> autenticacion = new ConcurrentHashMap<>();

    public RateLimitFilter(
            @Value("${rate-limit.requests-per-minute:300}") int limiteGeneral,
            @Value("${rate-limit.auth-requests-per-minute:10}") int limiteAutenticacion,
            @Value("${frontend.origin:http://localhost:5173}") String frontendOrigin) {
        this.limiteGeneral = limiteGeneral;
        this.limiteAutenticacion = limiteAutenticacion;
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String ip = identificarCliente(request);
        String path = request.getRequestURI();

        boolean esRutaDeAutenticacion =
                path.equals("/personas/login") || path.equals("/personas/register");

        boolean permitido = esRutaDeAutenticacion
                ? contar(autenticacion, ip, limiteAutenticacion)
                : contar(generales, ip, limiteGeneral);

        if (!permitido) {
            response.setHeader("Retry-After", "60");
            GatewayErrorWriter.escribir(
                    request,
                    response,
                    frontendOrigin,
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "TOO_MANY_REQUESTS",
                    "Demasiadas solicitudes. Esperá un minuto y volvé a intentar.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Ventana fija: al primer request de cada minuto se abre una ventana nueva.
     */
    private boolean contar(Map<String, Ventana> ventanas, String ip, int limite) {
        long ahora = System.currentTimeMillis();

        if (ventanas.size() > MAX_IPS_EN_MEMORIA) {
            ventanas.entrySet().removeIf(e -> ahora - e.getValue().inicio() >= VENTANA_MS);
        }

        Ventana ventana = ventanas.compute(ip, (clave, existente) -> {
            if (existente == null || ahora - existente.inicio() >= VENTANA_MS) {
                return new Ventana(ahora, new AtomicInteger(1));
            }
            existente.cuenta().incrementAndGet();
            return existente;
        });

        return ventana.cuenta().get() <= limite;
    }

    /**
     * Toma la primera IP de X-Forwarded-For cuando hay un proxy delante y cae a
     * la dirección remota en desarrollo.
     */
    private String identificarCliente(HttpServletRequest request) {
        String reenviada = request.getHeader("X-Forwarded-For");
        if (reenviada != null && !reenviada.isBlank()) {
            return reenviada.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
