package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class DiaRutinaNotFoundException extends BusinessException {

    public DiaRutinaNotFoundException(String mensaje) {
        super(mensaje, HttpStatus.NOT_FOUND);
    }
}
