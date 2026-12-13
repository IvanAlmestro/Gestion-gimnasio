package gim.microservicio.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import gim.microservicio.exception.response.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Escribe respuestas de error en JSON con el mismo formato que ApiError.
 * Se usa desde los filters de Spring Security, donde el @RestControllerAdvice
 * no llega a intervenir.
 */
public final class RestErrorWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    private RestErrorWriter() {
    }

    public static void escribir(HttpServletResponse response, HttpStatus status, String mensaje) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiError error = new ApiError(LocalDateTime.now(), status.value(), status.name(), mensaje);
        MAPPER.writeValue(response.getWriter(), error);
    }
}
