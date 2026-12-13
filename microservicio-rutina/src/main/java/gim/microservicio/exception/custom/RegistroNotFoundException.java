package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class RegistroNotFoundException extends BusinessException {

    public RegistroNotFoundException(String mensaje) {
        super(mensaje, HttpStatus.NOT_FOUND);
    }
}
