package gim.microservicio.controller;

import gim.microservicio.dto.EjercicioDTO;
import gim.microservicio.dto.GuardarEjercicioDTO;
import gim.microservicio.service.EjercicioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ejercicios")
public class EjercicioController {

    private final EjercicioService ejercicioService;

    public EjercicioController(EjercicioService ejercicioService) {
        this.ejercicioService = ejercicioService;
    }

    @GetMapping
    public ResponseEntity<List<EjercicioDTO>> obtenerEjercicios() {
        return ResponseEntity.ok(ejercicioService.obtenerEjercicios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EjercicioDTO> obtenerEjercicio(@PathVariable Long id) {
        return ResponseEntity.ok(ejercicioService.obtenerEjercicio(id));
    }

    @PostMapping
    public ResponseEntity<EjercicioDTO> crearEjercicio(
            @Valid @RequestBody GuardarEjercicioDTO ejercicio) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ejercicioService.crearEjercicio(ejercicio));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EjercicioDTO> actualizarEjercicio(
            @PathVariable Long id,
            @Valid @RequestBody GuardarEjercicioDTO ejercicio
    ) {
        return ResponseEntity.ok(ejercicioService.actualizarEjercicio(id, ejercicio));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEjercicio(@PathVariable Long id) {
        ejercicioService.eliminarEjercicio(id);
        return ResponseEntity.noContent().build();
    }
}
