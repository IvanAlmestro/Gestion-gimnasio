package gim.microservicio.dto;

import gim.microservicio.enums.Objetivo;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActualizarRutinaDTO {

    @Size(max = 255, message = "El nombre de la rutina es demasiado largo")
    private String nombre;

    @Size(max = 255, message = "La descripción es demasiado larga")
    private String descripcion;

    private Objetivo objetivo;

}
