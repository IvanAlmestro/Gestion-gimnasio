package gim.microservicio.dto;
import gim.microservicio.enums.Objetivo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CrearRutinaDTO {

    @NotBlank(message = "El nombre de la rutina es obligatorio")
    @Size(max = 255, message = "El nombre de la rutina es demasiado largo")
    private String nombre;

    @Size(max = 255, message = "La descripción es demasiado larga")
    private String descripcion;

    private Objetivo objetivo;

    @Valid
    private List<CrearDiaRutinaDTO> dias;

    private Long idUsuario;
}
