package pe.edu.pe.mspracticas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pe.mspracticas.enums.EstadoPracticas;
import pe.edu.pe.mspracticas.repository.PracticasRepository;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/practicas/seleccion")
public class SelectionStatusController {

    private final PracticasRepository practicasRepository;

    public SelectionStatusController(PracticasRepository practicasRepository) {
        this.practicasRepository = practicasRepository;
    }

    @GetMapping("/validacion")
    public ResponseEntity<?> validarSeleccion(@RequestParam("codigo") String codigoEstudiante) {
        boolean activa = practicasRepository.existsByCodigoEstudianteAndEstadoIn(
                codigoEstudiante, Arrays.asList(EstadoPracticas.PORVALIDAR, EstadoPracticas.ACTIVO));
        if (activa) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "error", "PRACTICA_ACTIVA",
                            "message", "El estudiante ya tiene una práctica en curso"
                    ));
        }
        return ResponseEntity.ok(Map.of("activa", false));
    }
}


