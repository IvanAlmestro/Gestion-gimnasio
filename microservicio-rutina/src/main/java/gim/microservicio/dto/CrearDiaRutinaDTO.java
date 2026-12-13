package gim.microservicio.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CrearDiaRutinaDTO {

    @NotBlank(message = "El nombre del día es obligatorio")
    @Size(max = 255, message = "El nombre del día es demasiado largo")
    private String nombre;

    @Valid
    private List<CrearEjercicioDiaDTO> ejercicios;
}
