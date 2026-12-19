package gim.microservicio.repository;

import gim.microservicio.entity.EjercicioDia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EjercicioDiaRepository extends JpaRepository<EjercicioDia, Long> {

    boolean existsByEjercicioId(Long ejercicioId);
}
