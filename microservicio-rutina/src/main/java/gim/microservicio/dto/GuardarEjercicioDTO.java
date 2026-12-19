package gim.microservicio.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GuardarEjercicioDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    private String nombre;

    @Min(value = 1, message = "Las series deben ser al menos 1")
    @Max(value = 50, message = "Las series no pueden superar 50")
    private Integer series;

    @Min(value = 1, message = "Las repeticiones deben ser al menos 1")
    @Max(value = 500, message = "Las repeticiones no pueden superar 500")
    private Integer repeticiones;

    @Size(max = 40, message = "El descanso no puede superar los 40 caracteres")
    private String descanso;

    @Min(value = 0, message = "El RIR no puede ser negativo")
    @Max(value = 10, message = "El RIR no puede superar 10")
    private Integer rir;

    @NotBlank(message = "El grupo muscular es obligatorio")
    @Size(max = 60, message = "El grupo muscular no puede superar los 60 caracteres")
    private String grupoMuscular;

    @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
    private String descripcion;

    @Size(max = 255, message = "La URL de la imagen no puede superar los 255 caracteres")
    private String imagenUrl;
}
