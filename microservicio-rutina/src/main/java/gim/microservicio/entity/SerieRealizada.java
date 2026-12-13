package gim.microservicio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "series_realizadas",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_serie_registro_ejercicio_numero",
                columnNames = {"registro_id", "ejercicio_dia_id", "numero_serie"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SerieRealizada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registro_id", nullable = false)
    private RegistroEntrenamiento registroEntrenamiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ejercicio_dia_id", nullable = false)
    private EjercicioDia ejercicioDia;

    @Column(name = "numero_serie", nullable = false)
    private Integer numeroSerie;

    @Column(nullable = false)
    private Double peso;

    @Column(nullable = false)
    private Integer reps;

    @Column
    private Integer rir;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
}
