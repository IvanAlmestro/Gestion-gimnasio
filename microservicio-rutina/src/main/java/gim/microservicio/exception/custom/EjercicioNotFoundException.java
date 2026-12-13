package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class EjercicioNotFoundException extends BusinessException {

    public EjercicioNotFoundException(String mensaje) {
        super(mensaje, HttpStatus.NOT_FOUND);
    }
}
