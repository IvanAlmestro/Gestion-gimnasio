package gim.microservicio.exception.handler;

import gim.microservicio.exception.custom.BusinessException;
import gim.microservicio.exception.response.ApiError;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> manejarBusinessException(BusinessException ex) {
        return construir(ex.getStatus(), ex.getMessage());
    }

    // Errores de @Valid en el cuerpo de la petición.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatearCampo)
                .collect(Collectors.joining("; "));

        return construir(HttpStatus.BAD_REQUEST,
                mensaje.isBlank() ? "Los datos enviados no son válidos" : mensaje);
    }

    // Errores de validación en parámetros de ruta o query.
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> manejarConstraintViolation(ConstraintViolationException ex) {
        String mensaje = ex.getConstraintViolations().stream()
                .map(violacion -> violacion.getPropertyPath() + ": " + violacion.getMessage())
                .collect(Collectors.joining("; "));

        return construir(HttpStatus.BAD_REQUEST,
                mensaje.isBlank() ? "Los datos enviados no son válidos" : mensaje);
    }

    // JSON mal formado o un valor de enum inexistente.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> manejarCuerpoInvalido(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> manejarAccesoDenegado(AccessDeniedException ex) {
        return construir(HttpStatus.FORBIDDEN, "No tenés permiso para realizar esta acción");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> manejarRutaInexistente(NoResourceFoundException ex) {
        return construir(HttpStatus.NOT_FOUND, "El recurso solicitado no existe");
    }

    // Red de seguridad: nunca exponer detalles internos al cliente.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarErrorInesperado(Exception ex) {
        log.error("Error inesperado no controlado", ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
    }

    private ResponseEntity<ApiError> construir(HttpStatus status, String mensaje) {
        ApiError error = new ApiError(LocalDateTime.now(), status.value(), status.name(), mensaje);
        return ResponseEntity.status(status).body(error);
    }

    private String formatearCampo(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }
}
