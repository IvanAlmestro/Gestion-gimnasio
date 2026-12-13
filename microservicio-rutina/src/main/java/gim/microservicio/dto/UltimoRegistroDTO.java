package gim.microservicio.dto;

import gim.microservicio.entity.SerieRealizada;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class UltimoRegistroDTO {

    private final Double peso;
    private final Integer reps;
    private final Integer rir;
    private final LocalDateTime fechaRegistro;

    public UltimoRegistroDTO(SerieRealizada serie) {
        this.peso = serie.getPeso();
        this.reps = serie.getReps();
        this.rir = serie.getRir();
        this.fechaRegistro = serie.getFechaRegistro();
    }
}
