package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class SerieRealizadaInvalidaException extends BusinessException {

    public SerieRealizadaInvalidaException(String mensaje) {
        super(mensaje, HttpStatus.BAD_REQUEST);
    }
}
