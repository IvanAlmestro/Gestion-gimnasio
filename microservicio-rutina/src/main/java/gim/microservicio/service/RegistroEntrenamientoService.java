package gim.microservicio.service;

import gim.microservicio.dto.SerieRealizadaDTO;
import gim.microservicio.entity.DiaRutina;
import gim.microservicio.entity.EjercicioDia;
import gim.microservicio.entity.RegistroEntrenamiento;
import gim.microservicio.entity.Rutina;
import gim.microservicio.entity.SerieRealizada;
import gim.microservicio.exception.custom.AccesoDenegadoException;
import gim.microservicio.exception.custom.DiaRutinaInvalidaException;
import gim.microservicio.exception.custom.DiaRutinaNotFoundException;
import gim.microservicio.exception.custom.RegistroNotFoundException;
import gim.microservicio.exception.custom.RutinaNotFoundException;
import gim.microservicio.exception.custom.SerieRealizadaInvalidaException;
import gim.microservicio.repository.DiaRutinaRepository;
import gim.microservicio.repository.EjercicioDiaRepository;
import gim.microservicio.repository.RegistroEntrenamientoRepository;
import gim.microservicio.repository.RutinaRepository;
import gim.microservicio.repository.SerieRealizadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RegistroEntrenamientoService {

    private final RegistroEntrenamientoRepository registroRepository;
    private final RutinaRepository rutinaRepository;
    private final DiaRutinaRepository diaRutinaRepository;
    private final EjercicioDiaRepository ejercicioDiaRepository;
    private final SerieRealizadaRepository serieRepository;

    public RegistroEntrenamientoService(
            RegistroEntrenamientoRepository registroRepository,
            RutinaRepository rutinaRepository,
            DiaRutinaRepository diaRutinaRepository,
            EjercicioDiaRepository ejercicioDiaRepository,
            SerieRealizadaRepository serieRepository) {
        this.registroRepository = registroRepository;
        this.rutinaRepository = rutinaRepository;
        this.diaRutinaRepository = diaRutinaRepository;
        this.ejercicioDiaRepository = ejercicioDiaRepository;
        this.serieRepository = serieRepository;
    }

    @Transactional
    public Long registrarInicio(Long usuarioId, Long rutinaId, Long diaRutinaId) {
        Rutina rutina = rutinaRepository.findById(rutinaId)
                .orElseThrow(() -> new RutinaNotFoundException("Rutina no encontrada con id: " + rutinaId));
        DiaRutina dia = diaRutinaRepository.findById(diaRutinaId)
                .orElseThrow(() -> new DiaRutinaNotFoundException("Día no encontrado con id: " + diaRutinaId));

        if (!rutina.getIdUsuario().equals(usuarioId)) {
            throw new AccesoDenegadoException("No tenés permiso para entrenar una rutina de otro usuario");
        }

        if (dia.getRutina() == null || !dia.getRutina().getId().equals(rutina.getId())) {
            throw new DiaRutinaInvalidaException("El día indicado no pertenece a la rutina");
        }

        RegistroEntrenamiento nuevoRegistro = new RegistroEntrenamiento();
        nuevoRegistro.setCompletado(false); // Nace incompleto
        nuevoRegistro.setUsuarioId(usuarioId);
        nuevoRegistro.setRutina(rutina);
        nuevoRegistro.setDiaRutina(dia);
        nuevoRegistro.setFechaCompletado(LocalDateTime.now());

        RegistroEntrenamiento guardado = registroRepository.save(nuevoRegistro);
        return guardado.getId(); // Devolvemos el ID para que React lo use después
    }

    @Transactional
    public void finalizarEntrenamiento(Long registroId, Long usuarioId) {
        RegistroEntrenamiento registro = obtenerRegistroDelUsuario(registroId, usuarioId);

        registro.setCompletado(true);
        registro.setFechaCompletado(LocalDateTime.now());
        registroRepository.save(registro);
    }

    /**
     * Persiste (o actualiza) las series completadas de un entrenamiento activo.
     * La clave (registro, ejercicio del día, número de serie) evita duplicados
     * si el frontend reenvía una serie ya guardada.
     */
    @Transactional
    public List<SerieRealizadaDTO> registrarSeries(Long registroId, List<SerieRealizadaDTO> series, Long usuarioId) {
        RegistroEntrenamiento registro = obtenerRegistroDelUsuario(registroId, usuarioId);

        if (series == null || series.isEmpty()) {
            throw new SerieRealizadaInvalidaException("No se recibieron series para guardar");
        }

        List<SerieRealizada> guardadas = new ArrayList<>();

        for (SerieRealizadaDTO dto : series) {
            if (dto.getEjercicioDiaId() == null || dto.getNumeroSerie() == null
                    || dto.getPeso() == null || dto.getReps() == null) {
                throw new SerieRealizadaInvalidaException(
                        "Cada serie debe incluir ejercicioDiaId, numeroSerie, peso y reps");
            }

            EjercicioDia ejercicioDia = ejercicioDiaRepository.findById(dto.getEjercicioDiaId())
                    .orElseThrow(() -> new SerieRealizadaInvalidaException(
                            "No existe el ejercicio del día con id: " + dto.getEjercicioDiaId()));

            if (registro.getDiaRutina() == null || ejercicioDia.getDiaRutina() == null
                    || !ejercicioDia.getDiaRutina().getId().equals(registro.getDiaRutina().getId())) {
                throw new SerieRealizadaInvalidaException(
                        "El ejercicio " + dto.getEjercicioDiaId() + " no pertenece al día del registro");
            }

            SerieRealizada serie = serieRepository
                    .findByRegistroEntrenamientoIdAndEjercicioDiaIdAndNumeroSerie(
                            registroId, ejercicioDia.getId(), dto.getNumeroSerie())
                    .orElseGet(SerieRealizada::new);

            serie.setRegistroEntrenamiento(registro);
            serie.setEjercicioDia(ejercicioDia);
            serie.setNumeroSerie(dto.getNumeroSerie());
            serie.setPeso(dto.getPeso());
            serie.setReps(dto.getReps());
            serie.setRir(dto.getRir());
            if (serie.getFechaRegistro() == null) {
                serie.setFechaRegistro(LocalDateTime.now());
            }

            guardadas.add(serieRepository.save(serie));
        }

        return guardadas.stream().map(SerieRealizadaDTO::new).toList();
    }

    @Transactional(readOnly = true)
    public List<SerieRealizadaDTO> obtenerSeries(Long registroId, Long usuarioId) {
        obtenerRegistroDelUsuario(registroId, usuarioId);

        return serieRepository
                .findByRegistroEntrenamientoIdOrderByEjercicioDiaIdAscNumeroSerieAsc(registroId)
                .stream()
                .map(SerieRealizadaDTO::new)
                .toList();
    }

    private RegistroEntrenamiento obtenerRegistroDelUsuario(Long registroId, Long usuarioId) {
        RegistroEntrenamiento registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new RegistroNotFoundException("Registro no encontrado con id: " + registroId));

        if (usuarioId == null || !usuarioId.equals(registro.getUsuarioId())) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a este registro");
        }
        return registro;
    }

    public Long obtenerTotalEntrenamientos(Long idUsuario) {
        return registroRepository.countByUsuarioIdAndCompletadoTrue(idUsuario);
    }

    public int obtenerRachaActual(Long idUsuario) {

        List<RegistroEntrenamiento> registros = registroRepository
                .findByUsuarioIdAndCompletadoTrueOrderByFechaCompletadoDesc(idUsuario);

        if (registros.isEmpty()) {
            return 0;
        }
        // 1. Extraemos solo las fechas (sin la hora) y quitamos repetidos del mismo día
        // Nota: Si tu campo fechaCompletado ya es LocalDate (y no LocalDateTime), borrá el .toLocalDate()
        List<LocalDate> fechas = registros.stream()
                .map(r -> r.getFechaCompletado().toLocalDate())
                .distinct()
                .toList();

        LocalDate hoy = LocalDate.now();
        LocalDate ultimoEntrenamiento = fechas.get(0);

        // 2. Si no entrenó ni hoy ni ayer, la racha ya se rompió y vale 0
        if (ultimoEntrenamiento.isBefore(hoy.minusDays(1))) {
            return 0;
        }
        // 3. Contamos hacia atrás cuántos días consecutivos entrenó
        int racha = 1;
        int i = 0;

        while (i < fechas.size() - 1 && fechas.get(i).minusDays(1).equals(fechas.get(i + 1))) {
            racha++;
            i++;
        }
        return racha;

    }

}
