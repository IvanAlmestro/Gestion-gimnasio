package gim.microservicio.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearEjercicioDiaDTO {

    @NotNull(message = "El ejercicio del catálogo es obligatorio")
    private Long ejercicioId; // El ID del catálogo que el usuario seleccionó

    @Positive(message = "Las series deben ser mayores a cero")
    private Integer series;

    @Positive(message = "Las repeticiones deben ser mayores a cero")
    private Integer repeticiones;

    @Size(max = 255, message = "Las notas son demasiado largas")
    private String notas;
}
