package gim.microservicio.repository;

import gim.microservicio.entity.SerieRealizada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SerieRealizadaRepository extends JpaRepository<SerieRealizada, Long> {

    List<SerieRealizada> findByRegistroEntrenamientoIdOrderByEjercicioDiaIdAscNumeroSerieAsc(Long registroId);

    Optional<SerieRealizada> findByRegistroEntrenamientoIdAndEjercicioDiaIdAndNumeroSerie(
            Long registroId,
            Long ejercicioDiaId,
            Integer numeroSerie
    );
}
