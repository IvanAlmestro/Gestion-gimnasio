package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class DiaRutinaInvalidaException extends BusinessException {

    public DiaRutinaInvalidaException(String mensaje) {
        super(mensaje, HttpStatus.BAD_REQUEST);
    }
}
