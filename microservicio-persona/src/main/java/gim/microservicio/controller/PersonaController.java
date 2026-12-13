package gim.microservicio.controller;

import gim.microservicio.dto.*;
import gim.microservicio.entity.HistorialPeso;
import gim.microservicio.exception.custom.AccesoDenegadoException;
import gim.microservicio.repository.HistorialPesoRepository;
import gim.microservicio.security.UsuarioAutenticado;
import gim.microservicio.service.PersonaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/personas")
public class PersonaController {

    private final PersonaService service;
    private final HistorialPesoRepository pesoRepository;

    public PersonaController(PersonaService service, HistorialPesoRepository pesoRepository){
        this.service = service;
        this.pesoRepository = pesoRepository;
    }

    //aclaracion: otro posible nombre seria obtenerPersonaPorID
    @GetMapping("/{id}")
    public ResponseEntity<PersonaPerfilDTO> obtenerPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        verificarPropietario(usuario, id);
        return ResponseEntity.ok(service.obtenerPerfil(id));
    }

    @PostMapping("/register")
    public ResponseEntity<PersonaPerfilDTO> registrar(@Valid @RequestBody RegistrarDTO persona){

        PersonaPerfilDTO nueva = service.registrar(persona);

        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginDTO datos){
        return ResponseEntity.ok(service.login(datos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonaPerfilDTO> actualizarPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPerfilDTO datos){
        verificarPropietario(usuario, id);
        return ResponseEntity.ok(service.actualizarPerfil(id, datos));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Map<String, String>> cambiarPassword(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id,
            @Valid @RequestBody CambiarPasswordDTO dto) {
        verificarPropietario(usuario, id);

        service.cambiarContrasena(id, dto);

        return ResponseEntity.ok(Collections.singletonMap("mensaje", "Contraseña actualizada exitosamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPersona(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        verificarPropietario(usuario, id);
        service.eliminarPersona(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/historial-peso")
    public ResponseEntity<List<HistorialPesoDTO>> obtenerHistorialPeso(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id){
        verificarPropietario(usuario, id);

        List<HistorialPeso> historial = pesoRepository.findByPersonaIdOrderByFechaAsc(id);

        List<HistorialPesoDTO> historialDTO = historial.stream().map(h -> {
            HistorialPesoDTO dto = new HistorialPesoDTO();
            dto.setPeso(h.getPeso());
            dto.setFecha(h.getFecha());
            return dto;
        }).toList();

        return ResponseEntity.ok(historialDTO);
    }

    private void verificarPropietario(UsuarioAutenticado usuario, Long id) {
        if (usuario == null || !usuario.id().equals(id)) {
            throw new AccesoDenegadoException("No tenés permiso para acceder a este perfil");
        }
    }

}
