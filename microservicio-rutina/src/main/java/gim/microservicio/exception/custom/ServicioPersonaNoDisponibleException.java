package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class ServicioPersonaNoDisponibleException extends BusinessException {

    public ServicioPersonaNoDisponibleException(String mensaje) {
        super(mensaje, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
