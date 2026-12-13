package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class AccesoDenegadoException extends BusinessException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje, HttpStatus.FORBIDDEN);
    }
}
