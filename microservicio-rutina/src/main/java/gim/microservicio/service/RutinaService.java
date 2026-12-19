package gim.microservicio.service;

import gim.microservicio.dto.*;
import gim.microservicio.entity.*;
import gim.microservicio.exception.custom.EjercicioNotFoundException;
import gim.microservicio.exception.custom.RutinaNotFoundException;
import gim.microservicio.repository.EjercicioRepository;
import gim.microservicio.repository.RegistroEntrenamientoRepository;
import gim.microservicio.repository.RutinaRepository;
import gim.microservicio.repository.SerieRealizadaRepository;
import gim.microservicio.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RutinaService {

    private final RutinaRepository rutinaRepository;
    private final EjercicioRepository ejercicioRepository;
    private final RegistroEntrenamientoRepository registroRepository;
    private final SerieRealizadaRepository serieRepository;
    private final AccesoPersonaService accesoPersonaService;

    public RutinaService(RutinaRepository rutinaRepository,
                         EjercicioRepository ejercicioRepository,
                         RegistroEntrenamientoRepository registroRepository,
                         SerieRealizadaRepository serieRepository,
                         AccesoPersonaService accesoPersonaService) {
        this.rutinaRepository = rutinaRepository;
        this.ejercicioRepository = ejercicioRepository;
        this.registroRepository = registroRepository;
        this.serieRepository = serieRepository;
        this.accesoPersonaService = accesoPersonaService;
    }

    @Transactional(readOnly = true)
    public RutinaDTO obtenerRutina(Long id, UsuarioAutenticado usuario) {
        Rutina rutina = obtenerRutinaAccesible(id, usuario);

        RutinaDTO dto = new RutinaDTO(rutina);
        enriquecerUltimoRegistro(dto, rutina.getIdUsuario());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<RutinaDTO> obtenerRutinasUsuario(Long idUsuario) {
        List<Rutina> rutinas = rutinaRepository.findByIdUsuario(idUsuario);

        return rutinas.stream().map(rutina -> {
            RutinaDTO dto = new RutinaDTO(rutina);
            if (rutina.isActiva()) {
                dto.setProximoDiaIndice(calcularProximoDia(idUsuario, rutina));
            }
            enriquecerUltimoRegistro(dto, idUsuario);
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<RutinaDTO> obtenerRutinasDeUsuario(Long idUsuario, UsuarioAutenticado usuario) {
        accesoPersonaService.verificarAccesoUsuario(usuario, idUsuario);
        return obtenerRutinasUsuario(idUsuario);
    }

    public RutinaDTO crearRutina(CrearRutinaDTO datos, UsuarioAutenticado usuario) {
        Long idObjetivo = datos.getIdUsuario() != null ? datos.getIdUsuario() : usuario.id();
        accesoPersonaService.verificarAccesoUsuario(usuario, idObjetivo);

        Rutina rutinaNueva = new Rutina();
        rutinaNueva.setNombre(datos.getNombre());
        rutinaNueva.setDescripcion(datos.getDescripcion());
        rutinaNueva.setObjetivo(datos.getObjetivo());
        rutinaNueva.setFechaCreacion(LocalDate.now());
        rutinaNueva.setIdUsuario(idObjetivo);

        // Iteramos sobre los días que manda el frontend
        if (datos.getDias() != null) {
            for (CrearDiaRutinaDTO diaDto : datos.getDias()) {
                DiaRutina dia = new DiaRutina();
                dia.setNombre(diaDto.getNombre());
                dia.setRutina(rutinaNueva); // Conectamos el día con la rutina padre

                // Iteramos sobre los ejercicios de ese día específico
                if (diaDto.getEjercicios() != null) {
                    for (CrearEjercicioDiaDTO ejDto : diaDto.getEjercicios()) {
                        EjercicioDia ficha = new EjercicioDia();
                        ficha.setSeries(ejDto.getSeries());
                        ficha.setRepeticiones(ejDto.getRepeticiones());
                        ficha.setNotas(ejDto.getNotas());
                        ficha.setDiaRutina(dia); // Conectamos la ficha con su día

                        // Buscamos el libro original en el catálogo
                        Ejercicio ejercicioCatalogo = ejercicioRepository.findById(ejDto.getEjercicioId())
                                .orElseThrow(() -> new EjercicioNotFoundException(
                                        "Ejercicio no encontrado en el catálogo: " + ejDto.getEjercicioId()));

                        ficha.setEjercicio(ejercicioCatalogo);

                        // Guardamos la ficha en la lista del día
                        dia.getEjerciciosDelDia().add(ficha);
                    }
                }
                // Guardamos el día en la lista de la rutina
                rutinaNueva.getDiasRutina().add(dia);
            }
        }
        // Hibernate guarda la Rutina, y por Cascade guarda los Días y las Fichas automáticamente
        rutinaRepository.save(rutinaNueva);
        return new RutinaDTO(rutinaNueva);
    }

    @Transactional
    public RutinaDTO actualizarRutina(ActualizarRutinaDTO datos, Long id, UsuarioAutenticado usuario) {
        Rutina rutina = obtenerRutinaAccesible(id, usuario);

        if (datos.getNombre() != null) {
            rutina.setNombre(datos.getNombre());
        }
        if (datos.getDescripcion() != null) {
            rutina.setDescripcion(datos.getDescripcion());
        }
        if (datos.getObjetivo() != null) {
            rutina.setObjetivo(datos.getObjetivo());
        }

        Rutina rutinaActualizada = rutinaRepository.save(rutina);

        return new RutinaDTO(rutinaActualizada);
    }

    public void eliminarRutina(Long id, UsuarioAutenticado usuario) {
        Rutina rutina = obtenerRutinaAccesible(id, usuario);
        rutinaRepository.delete(rutina);
    }

    @Transactional
    public void activarRutina(Long idRutina, UsuarioAutenticado usuario) {

        // 1. Buscamos la rutina que el usuario tocó y verificamos que tenga acceso
        Rutina rutinaDestino = obtenerRutinaAccesible(idRutina, usuario);

        // 2. Buscamos todas las rutinas que le pertenecen a este mismo alumno
        Long idUsuario = rutinaDestino.getIdUsuario();
        List<Rutina> todasLasRutinas = rutinaRepository.findByIdUsuario(idUsuario);

        // 3. Recorremos la lista: prendemos la elegida y apagamos el resto
        for (Rutina rutina : todasLasRutinas) {
            if (rutina.getId().equals(idRutina)) {
                rutina.setActiva(true);
            } else {
                rutina.setActiva(false);
            }
        }

        // 4. Guardamos todas las rutinas actualizadas de una sola vez
        rutinaRepository.saveAll(todasLasRutinas);
    }

    @Transactional(readOnly = true)
    public RutinaDTO obtenerRutinaActiva(Long idUsuario, UsuarioAutenticado usuario) {
        accesoPersonaService.verificarAccesoUsuario(usuario, idUsuario);

        // 1. Buscamos la rutina activa. Si no hay ninguna, devolvemos null
        Rutina rutinaActiva = rutinaRepository.findByIdUsuarioAndActivaTrue(idUsuario)
                .orElse(null);

        if (rutinaActiva == null) {
            return null; // Si no hay activa, devolvemos null
        }

        RutinaDTO dto = new RutinaDTO(rutinaActiva);

        // 2. Buscamos el último entrenamiento de esta rutina
        RegistroEntrenamiento ultimoRegistro = registroRepository
                .findTopByUsuarioIdAndRutinaIdOrderByFechaCompletadoDesc(idUsuario, rutinaActiva.getId())
                .orElse(null);
        int proximoIndice = 0;

        // 3. Si ya entrenó antes, calculamos el siguiente
        if (ultimoRegistro != null && ultimoRegistro.getDiaRutina() != null) {
            List<DiaRutina> dias = rutinaActiva.getDiasRutina();
            for (int i = 0; i < dias.size(); i++) {
                if (dias.get(i).getId().equals(ultimoRegistro.getDiaRutina().getId())) {
                    proximoIndice = i + 1;
                }
            }
            if (proximoIndice >= dias.size()) {
                proximoIndice = 0;
            }
        }

        dto.setProximoDiaIndice(proximoIndice);
        enriquecerUltimoRegistro(dto, idUsuario);

        return dto;
    }

    /**
     * Completa el campo ultimoRegistro de cada ejercicio con el peso/reps de la
     * última sesión finalizada por el usuario para esa rutina.
     */
    private void enriquecerUltimoRegistro(RutinaDTO dto, Long usuarioId) {
        if (dto == null || dto.getId() == null || usuarioId == null || dto.getDiasRutina() == null) {
            return;
        }

        RegistroEntrenamiento ultimoRegistro = registroRepository
                .findTopByUsuarioIdAndRutinaIdAndCompletadoTrueOrderByFechaCompletadoDesc(usuarioId, dto.getId())
                .orElse(null);

        if (ultimoRegistro == null) {
            return;
        }

        // Nos quedamos con la primera serie registrada de cada ejercicio (menor número)
        Map<Long, UltimoRegistroDTO> porEjercicio = serieRepository
                .findByRegistroEntrenamientoIdOrderByEjercicioDiaIdAscNumeroSerieAsc(ultimoRegistro.getId())
                .stream()
                .collect(Collectors.toMap(
                        serie -> serie.getEjercicioDia().getId(),
                        UltimoRegistroDTO::new,
                        (primera, segunda) -> primera
                ));

        for (DiaRutinaDTO dia : dto.getDiasRutina()) {
            if (dia.getEjercicios() == null) {
                continue;
            }
            for (EjercicioDiaDTO ejercicio : dia.getEjercicios()) {
                ejercicio.setUltimoRegistro(porEjercicio.get(ejercicio.getId()));
            }
        }
    }

    private Rutina obtenerRutinaAccesible(Long id, UsuarioAutenticado usuario) {
        Rutina rutina = rutinaRepository.findById(id)
                .orElseThrow(() -> new RutinaNotFoundException("No existe rutina con ese ID"));

        accesoPersonaService.verificarAccesoUsuario(usuario, rutina.getIdUsuario());
        return rutina;
    }

    private int calcularProximoDia(Long usuarioId, Rutina rutina) {
        RegistroEntrenamiento ultimoRegistro = registroRepository
                .findTopByUsuarioIdAndRutinaIdOrderByFechaCompletadoDesc(usuarioId, rutina.getId())
                .orElse(null);

        // Si nunca entrenó esta rutina, empieza por el día 0
        if (ultimoRegistro == null || ultimoRegistro.getDiaRutina() == null) {
            return 0;
        }

        List<DiaRutina> dias = rutina.getDiasRutina();
        for (int i = 0; i < dias.size(); i++) {
            if (dias.get(i).getId().equals(ultimoRegistro.getDiaRutina().getId())) {
                int proximo = i + 1; // Siguiente día
                return proximo >= dias.size() ? 0 : proximo; // Si terminó la rutina, reinicia a 0
            }
        }
        return 0;
    }

}
