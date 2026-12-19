package gim.microservicio.controller;

import gim.microservicio.dto.SerieRealizadaDTO;
import gim.microservicio.exception.custom.AccesoDenegadoException;
import gim.microservicio.security.UsuarioAutenticado;
import gim.microservicio.service.AccesoPersonaService;
import gim.microservicio.service.RegistroEntrenamientoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registros")
public class RegistroEntrenamientoController {

    private final RegistroEntrenamientoService registroService;
    private final AccesoPersonaService accesoPersonaService;

    public RegistroEntrenamientoController(RegistroEntrenamientoService registroService,
                                           AccesoPersonaService accesoPersonaService){
        this.registroService = registroService;
        this.accesoPersonaService = accesoPersonaService;
    }

    @GetMapping("/usuario/{idUsuario}/diasEntrenados")
    public ResponseEntity<Long> obtenerTotalEntrenamientos(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario){
        // El alumno ve sus datos y su profesor puede ver los del alumno.
        accesoPersonaService.verificarAccesoUsuario(usuario, idUsuario);
        return ResponseEntity.ok(registroService.obtenerTotalEntrenamientos(idUsuario));
    }

    @GetMapping("/usuario/{idUsuario}/racha")
    public ResponseEntity<Integer> obtenerRachaActual(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario) {
        // El alumno ve sus datos y su profesor puede ver los del alumno.
        accesoPersonaService.verificarAccesoUsuario(usuario, idUsuario);
        return ResponseEntity.ok(registroService.obtenerRachaActual(idUsuario));
    }

    // El endpoint para empezar a entrenar
    @PostMapping("/usuario/{usuarioId}/rutina/{rutinaId}/comenzar/{diaRutinaId}")
    public ResponseEntity<Long> comenzarEntrenamiento(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long usuarioId,
            @PathVariable Long rutinaId,
            @PathVariable Long diaRutinaId) {
        // Solo el propio alumno inicia su entrenamiento; el profesor no entrena por él.
        verificarPropietario(usuario, usuarioId);
        Long idRegistro = registroService.registrarInicio(usuarioId, rutinaId, diaRutinaId);
        return ResponseEntity.ok(idRegistro);
    }

    @PutMapping("/{registroId}/finalizar")
    public ResponseEntity<String> finalizarEntrenamiento(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long registroId) {
        registroService.finalizarEntrenamiento(registroId, usuario.id());
        return ResponseEntity.ok("¡Rutina completada!");
    }

    // Guarda (o actualiza) las series completadas del entrenamiento activo
    @PostMapping("/{registroId}/series")
    public ResponseEntity<List<SerieRealizadaDTO>> registrarSeries(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long registroId,
            @RequestBody List<SerieRealizadaDTO> series) {
        return ResponseEntity.ok(registroService.registrarSeries(registroId, series, usuario.id()));
    }

    // Devuelve las series ya persistidas de un registro (útil para verificar/recuperar)
    @GetMapping("/{registroId}/series")
    public ResponseEntity<List<SerieRealizadaDTO>> obtenerSeries(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long registroId) {
        return ResponseEntity.ok(registroService.obtenerSeries(registroId, usuario.id()));
    }

    private void verificarPropietario(UsuarioAutenticado usuario, Long idUsuario) {
        if (usuario == null || !usuario.id().equals(idUsuario)) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a los registros de otro usuario");
        }
    }

}
