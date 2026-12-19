package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class EjercicioEnUsoException extends BusinessException {

    public EjercicioEnUsoException(String mensaje) {
        super(mensaje, HttpStatus.CONFLICT);
    }
}
