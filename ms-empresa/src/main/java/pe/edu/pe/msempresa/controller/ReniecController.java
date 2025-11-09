package pe.edu.pe.msempresa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.msempresa.dto.ReniecResponse;
import pe.edu.pe.msempresa.service.ReniecService;

@RestController
@RequestMapping("/api/reniec")
@RequiredArgsConstructor
@Tag(name = "RENIEC", description = "API para consultas a RENIEC")
public class ReniecController {

    private final ReniecService reniecService;

    @GetMapping("/dni/{dni}")
    @Operation(summary = "Consultar DNI", description = "Consulta información de una persona por su DNI")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "DNI encontrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "DNI inválido"),
            @ApiResponse(responseCode = "404", description = "DNI no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ReniecResponse> consultarDni(
            @Parameter(description = "Número de DNI de 8 dígitos", example = "12345678")
            @PathVariable String dni) {
        
        try {
            ReniecResponse response = reniecService.consultarDni(dni);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().build();
        }
    }
}