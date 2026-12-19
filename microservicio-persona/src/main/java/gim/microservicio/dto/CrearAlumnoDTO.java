package gim.microservicio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos que carga un profesor (rol TRAINER) para dar de alta a un alumno.
 */
@Getter
@Setter
public class CrearAlumnoDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 255, message = "El email es demasiado largo")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
    private String password;

    @Size(max = 50, message = "El objetivo es demasiado largo")
    private String objetivo;

    @PositiveOrZero(message = "El peso inicial no puede ser negativo")
    private Double pesoInicial;

    @PositiveOrZero(message = "El peso meta no puede ser negativo")
    private Double pesoMeta;

    @Positive(message = "La altura debe ser mayor a cero")
    private Double altura;
}
