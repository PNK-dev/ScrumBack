package pe.edu.pe.msformularios.controller;

import pe.edu.pe.msformularios.application.dto.FormularioRequestDTO;
import pe.edu.pe.msformularios.application.dto.FormularioResponseDTO;
import pe.edu.pe.msformularios.service.FormularioService; // Importar la interfaz de Service
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/formularios")
public class FormularioController {

    private final FormularioService formularioService;

    @Autowired
    public FormularioController(FormularioService formularioService) {
        this.formularioService = formularioService;
    }

    /**
     * Endpoint: POST /api/v1/formularios
     * Crea un nuevo formulario con su estructura anidada de preguntas y opciones.
     */
    @PostMapping
    public ResponseEntity<FormularioResponseDTO> crearFormulario(
            @Valid @RequestBody FormularioRequestDTO formularioRequestDTO) {

        FormularioResponseDTO responseDTO = formularioService.crearFormulario(formularioRequestDTO);

        // Retorna la respuesta con el estado HTTP 201 (CREATED)
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    /**
     * Endpoint: GET /api/v1/formularios/{id}
     * Obtiene un formulario por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<FormularioResponseDTO> obtenerFormulario(@PathVariable Long id) {

        FormularioResponseDTO responseDTO = formularioService.obtenerFormularioPorId(id);

        // Retorna la respuesta con el estado HTTP 200 (OK)
        return ResponseEntity.ok(responseDTO);
    }

    // ==========================================================
    // NUEVO ENDPOINT: ACTUALIZAR FORMULARIO (PUT)
    // ==========================================================
    /**
     * Endpoint: PUT /api/v1/formularios/{id}
     * Actualiza completamente un formulario existente (incluyendo preguntas y opciones anidadas).
     */
    @PutMapping("/{id}")
    public ResponseEntity<FormularioResponseDTO> actualizarFormulario(
            @PathVariable Long id,
            @Valid @RequestBody FormularioRequestDTO formularioRequestDTO) {

        // Llama al servicio para ejecutar la lógica de actualización/eliminación
        FormularioResponseDTO responseDTO = formularioService.actualizarFormulario(id, formularioRequestDTO);

        // Retorna el estado HTTP 200 (OK)
        return ResponseEntity.ok(responseDTO);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Retorna 204 No Content en caso de éxito
    public void eliminarFormulario(@PathVariable Long id) {

        formularioService.eliminarFormulario(id);

        // No retorna cuerpo (void), solo el estado 204.
    }
}