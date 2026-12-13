package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class PasswordIncorrectaException extends BusinessException {

    public PasswordIncorrectaException(String mensaje) {
        super(mensaje, HttpStatus.BAD_REQUEST);
    }
}
