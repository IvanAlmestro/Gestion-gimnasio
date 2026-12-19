package gim.microservicio.repository;

import gim.microservicio.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface PersonaRepository  extends JpaRepository<Persona, Long> {

    Optional<Persona> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Persona> findByEntrenadorIdOrderByNombreAsc(Long entrenadorId);
    boolean existsByIdAndEntrenadorId(Long id, Long entrenadorId);
}
