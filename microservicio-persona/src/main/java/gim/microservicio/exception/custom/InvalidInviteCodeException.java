package gim.microservicio.exception.custom;

import org.springframework.http.HttpStatus;

public class InvalidInviteCodeException extends BusinessException {

    public InvalidInviteCodeException(String mensaje) {
        super(mensaje, HttpStatus.BAD_REQUEST);
    }
}
