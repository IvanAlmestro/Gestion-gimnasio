package gim.microservicio.service;

import gim.microservicio.dto.EjercicioDTO;
import gim.microservicio.dto.GuardarEjercicioDTO;
import gim.microservicio.entity.Ejercicio;
import gim.microservicio.exception.custom.EjercicioDuplicadoException;
import gim.microservicio.exception.custom.EjercicioEnUsoException;
import gim.microservicio.exception.custom.EjercicioNotFoundException;
import gim.microservicio.repository.EjercicioDiaRepository;
import gim.microservicio.repository.EjercicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EjercicioService {

    private final EjercicioRepository ejercicioRepository;
    private final EjercicioDiaRepository ejercicioDiaRepository;

    public EjercicioService(EjercicioRepository ejercicioRepository,
                            EjercicioDiaRepository ejercicioDiaRepository) {
        this.ejercicioRepository = ejercicioRepository;
        this.ejercicioDiaRepository = ejercicioDiaRepository;
    }

    @Transactional(readOnly = true)
    public List<EjercicioDTO> obtenerEjercicios() {
        return ejercicioRepository.findAll()
                .stream()
                .map(EjercicioDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public EjercicioDTO obtenerEjercicio(Long id) {
        Ejercicio ejercicio = ejercicioRepository.findById(id)
                .orElseThrow(() -> new EjercicioNotFoundException("No existe ejercicio con ese ID"));

        return new EjercicioDTO(ejercicio);
    }

    @Transactional
    public EjercicioDTO crearEjercicio(GuardarEjercicioDTO datos) {
        String nombre = limpiar(datos.getNombre());
        if (ejercicioRepository.existsByNombreIgnoreCase(nombre)) {
            throw new EjercicioDuplicadoException("Ya existe un ejercicio con ese nombre");
        }

        Ejercicio ejercicio = new Ejercicio();
        aplicarDatos(ejercicio, datos);
        return new EjercicioDTO(ejercicioRepository.save(ejercicio));
    }

    @Transactional
    public void eliminarEjercicio(Long id) {
        if (!ejercicioRepository.existsById(id)) {
            throw new EjercicioNotFoundException("No existe ejercicio con ese ID");
        }
        if (ejercicioDiaRepository.existsByEjercicioId(id)) {
            throw new EjercicioEnUsoException(
                    "No se puede eliminar el ejercicio porque está asignado a una o más rutinas");
        }
        ejercicioRepository.deleteById(id);
    }

    @Transactional
    public EjercicioDTO actualizarEjercicio(Long id, GuardarEjercicioDTO datos) {
        Ejercicio ejercicio = ejercicioRepository.findById(id)
                .orElseThrow(() -> new EjercicioNotFoundException("Ejercicio no encontrado"));

        String nombre = limpiar(datos.getNombre());
        if (ejercicioRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new EjercicioDuplicadoException("Ya existe un ejercicio con ese nombre");
        }

        aplicarDatos(ejercicio, datos);
        return new EjercicioDTO(ejercicioRepository.save(ejercicio));
    }

    private void aplicarDatos(Ejercicio ejercicio, GuardarEjercicioDTO datos) {
        ejercicio.setNombre(limpiar(datos.getNombre()));
        ejercicio.setSeries(datos.getSeries());
        ejercicio.setRepeticiones(datos.getRepeticiones());
        ejercicio.setDescanso(limpiar(datos.getDescanso()));
        ejercicio.setRir(datos.getRir());
        ejercicio.setGrupoMuscular(limpiar(datos.getGrupoMuscular()));
        ejercicio.setDescripcion(limpiar(datos.getDescripcion()));
        ejercicio.setImagenUrl(limpiar(datos.getImagenUrl()));
    }

    private String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
