package gim.microservicio.dto;

import gim.microservicio.entity.SerieRealizada;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class SerieRealizadaDTO {

    private Long id;

    @NotNull(message = "El ejercicio del día es obligatorio")
    private Long ejercicioDiaId;

    @NotNull(message = "El número de serie es obligatorio")
    @Min(value = 1, message = "El número de serie debe ser mayor a cero")
    private Integer numeroSerie;

    @NotNull(message = "El peso es obligatorio")
    @PositiveOrZero(message = "El peso no puede ser negativo")
    private Double peso;

    @NotNull(message = "Las repeticiones son obligatorias")
    @PositiveOrZero(message = "Las repeticiones no pueden ser negativas")
    private Integer reps;

    @PositiveOrZero(message = "El RIR no puede ser negativo")
    private Integer rir;

    private LocalDateTime fechaRegistro;

    public SerieRealizadaDTO(SerieRealizada serie) {
        this.id = serie.getId();
        this.ejercicioDiaId = serie.getEjercicioDia().getId();
        this.numeroSerie = serie.getNumeroSerie();
        this.peso = serie.getPeso();
        this.reps = serie.getReps();
        this.rir = serie.getRir();
        this.fechaRegistro = serie.getFechaRegistro();
    }
}
