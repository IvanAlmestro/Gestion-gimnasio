package gestion.gim.apigateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Escribe respuestas de error del gateway con el mismo formato que los
 * microservicios ({status, error, mensaje}) y con los headers CORS necesarios
 * para que el navegador pueda leerlas.
 */
final class GatewayErrorWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private GatewayErrorWriter() {
    }

    static void escribir(HttpServletRequest request,
                         HttpServletResponse response,
                         String frontendOrigin,
                         int status,
                         String codigo,
                         String mensaje) throws IOException {

        String origin = request.getHeader("Origin");
        if (origin != null && Arrays.stream(frontendOrigin.split(","))
                .map(String::trim)
                .anyMatch(origin::equals)) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Vary", "Origin");
        }

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("status", status);
        cuerpo.put("error", codigo);
        cuerpo.put("mensaje", mensaje);
        MAPPER.writeValue(response.getWriter(), cuerpo);
    }
}
