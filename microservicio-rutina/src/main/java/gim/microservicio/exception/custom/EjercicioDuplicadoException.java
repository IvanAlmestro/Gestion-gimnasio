package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class EjercicioDuplicadoException extends BusinessException {

    public EjercicioDuplicadoException(String mensaje) {
        super(mensaje, HttpStatus.CONFLICT);
    }
}
