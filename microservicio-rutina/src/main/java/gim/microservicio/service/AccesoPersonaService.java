package gim.microservicio.service;

import gim.microservicio.exception.custom.AccesoDenegadoException;
import gim.microservicio.exception.custom.PersonaNotFoundException;
import gim.microservicio.exception.custom.ServicioPersonaNoDisponibleException;
import gim.microservicio.security.UsuarioAutenticado;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Valida accesos a datos de otros usuarios llamando a microservicio-persona con
 * el token original. Así la relación profesor-alumno vive en un solo lugar
 * (persona) y rutina no duplica esa lógica.
 */
@Service
public class AccesoPersonaService {

    private static final Logger log = LoggerFactory.getLogger(AccesoPersonaService.class);

    private final RestTemplate restTemplate;

    @Value("${persona.service.url:http://localhost:8080}")
    private String personaServiceUrl;

    public AccesoPersonaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Permite el acceso si el usuario es el propio dueño o, cuando es TRAINER,
     * si persona confirma que el dueño es su alumno.
     */
    public void verificarAccesoUsuario(UsuarioAutenticado usuario, Long idUsuario) {
        if (usuario == null || idUsuario == null) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a los datos de otro usuario");
        }
        if (usuario.id().equals(idUsuario)) {
            return;
        }
        if (!"TRAINER".equals(usuario.rol())) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a los datos de otro usuario");
        }
        verificarAlumnoDelProfesor(idUsuario);
    }

    /**
     * Pide el perfil del alumno con el token actual. Persona responde 200 solo
     * si el token pertenece a su profesor (o al propio alumno).
     */
    public void verificarAlumnoDelProfesor(Long idAlumno) {
        String baseUrl = personaServiceUrl.endsWith("/")
                ? personaServiceUrl.substring(0, personaServiceUrl.length() - 1)
                : personaServiceUrl;
        String url = baseUrl + "/personas/" + idAlumno;

        HttpHeaders headers = new HttpHeaders();
        HttpServletRequest request = currentRequest();
        if (request != null) {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && !authHeader.isEmpty()) {
                headers.set(HttpHeaders.AUTHORIZATION, authHeader);
            }
        }

        try {
            restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Object.class);
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a este alumno");
        } catch (HttpClientErrorException.NotFound e) {
            throw new PersonaNotFoundException("El alumno con ese ID no existe");
        } catch (RestClientException e) {
            log.warn("No se pudo validar el alumno {} con persona: {}", idAlumno, e.getMessage());
            throw new ServicioPersonaNoDisponibleException(
                    "No se pudo validar el acceso con el servicio de personas");
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest();
        }
        return null;
    }
}
