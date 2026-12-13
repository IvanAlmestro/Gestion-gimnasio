package gim.microservicio.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ActualizarPerfilDTO {

    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    private String nombre;

    @Size(min = 3, max = 50, message = "El apellido debe tener entre 3 y 50 caracteres")
    private String apellido;

    @Positive(message = "La altura debe ser mayor a cero")
    private Double altura;

    @PositiveOrZero(message = "El peso actual no puede ser negativo")
    private Double pesoActual;

    @PositiveOrZero(message = "El peso inicial no puede ser negativo")
    private Double pesoInicial;

    @PositiveOrZero(message = "El peso meta no puede ser negativo")
    private Double pesoMeta;

    @Size(max = 50, message = "El objetivo es demasiado largo")
    private String objetivo;

    private String fotoPerfil;
}
