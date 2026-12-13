package gim.microservicio.controller;

import gim.microservicio.dto.ActualizarRutinaDTO;
import gim.microservicio.dto.CrearRutinaDTO;
import gim.microservicio.dto.RutinaDTO;
import gim.microservicio.exception.custom.AccesoDenegadoException;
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
        // El dueño siempre es el usuario autenticado, nunca el id que manda el cliente.
        datos.setIdUsuario(usuario.id());
        RutinaDTO nueva = service.crearRutina(datos);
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
        return ResponseEntity.ok(service.obtenerRutina(id, usuario.id()));
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<RutinaDTO>> obtenerRutinasUsuario(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario){
        verificarUsuario(usuario, idUsuario);
        return ResponseEntity.ok(service.obtenerRutinasUsuario(idUsuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RutinaDTO> actualizarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id,
            @Valid @RequestBody ActualizarRutinaDTO datos){
        return ResponseEntity.ok(service.actualizarRutina(datos, id, usuario.id()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        service.eliminarRutina(id, usuario.id());
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}/activar")
    public ResponseEntity<String> activarRutina(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id) {
        service.activarRutina(id, usuario.id());
        return ResponseEntity.ok("Rutina activada con éxito");
    }

    @GetMapping("/usuario/{idUsuario}/activa")
    public ResponseEntity<RutinaDTO> obtenerRutinaActiva(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idUsuario){
        verificarUsuario(usuario, idUsuario);
        RutinaDTO rutinaActiva = service.obtenerRutinaActiva(idUsuario);
        if (rutinaActiva == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(rutinaActiva);
    }

    private void verificarUsuario(UsuarioAutenticado usuario, Long idUsuario) {
        if (usuario == null || !usuario.id().equals(idUsuario)) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a las rutinas de otro usuario");
        }
    }

}
