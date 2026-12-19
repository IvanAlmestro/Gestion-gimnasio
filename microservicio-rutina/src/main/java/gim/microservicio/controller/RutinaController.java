package gim.microservicio.controller;

import gim.microservicio.dto.ActualizarRutinaDTO;
import gim.microservicio.dto.CrearRutinaDTO;
import gim.microservicio.dto.RutinaDTO;
import gim.microservicio.security.UsuarioAutenticado;
import gim.microservicio.service.RutinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rutinas")
public class RutinaController {

    private final RutinaService service;

    public RutinaController(RutinaService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RutinaDTO> crearRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody CrearRutinaDTO datos){
        // El servicio valida que el destino sea el propio usuario o un alumno del profesor.
        RutinaDTO nueva = service.crearRutina(datos, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    // Lista únicamente las rutinas del usuario autenticado.
    @GetMapping
    public ResponseEntity<List<RutinaDTO>> obtenerRutinas(
            @AuthenticationPrincipal UsuarioAutenticado usuario){
        return ResponseEntity.ok(service.obtenerRutinasUsuario(usuario.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RutinaDTO> obtenerRutinaId(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        return ResponseEntity.ok(service.obtenerRutina(id, usuario));
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<RutinaDTO>> obtenerRutinasUsuario(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario){
        return ResponseEntity.ok(service.obtenerRutinasDeUsuario(idUsuario, usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RutinaDTO> actualizarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id,
            @Valid @RequestBody ActualizarRutinaDTO datos){
        return ResponseEntity.ok(service.actualizarRutina(datos, id, usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        service.eliminarRutina(id, usuario);
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}/activar")
    public ResponseEntity<String> activarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id) {
        service.activarRutina(id, usuario);
        return ResponseEntity.ok("Rutina activada con éxito");
    }

    @GetMapping("/usuario/{idUsuario}/activa")
    public ResponseEntity<RutinaDTO> obtenerRutinaActiva(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario){
        RutinaDTO rutinaActiva = service.obtenerRutinaActiva(idUsuario, usuario);
        if (rutinaActiva == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(rutinaActiva);
    }

}
