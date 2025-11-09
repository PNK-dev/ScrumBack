package pe.edu.pe.msempresa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.msempresa.dto.SunatResponse;
import pe.edu.pe.msempresa.service.SunatService;

@RestController
@RequestMapping("/api/sunat")
@RequiredArgsConstructor
@Tag(name = "SUNAT", description = "API para consultas a SUNAT")
public class SunatController {

    private final SunatService sunatService;

    @GetMapping("/ruc/{ruc}")
    @Operation(summary = "Consultar RUC", description = "Consulta información de una empresa por su RUC")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "RUC encontrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "RUC inválido"),
            @ApiResponse(responseCode = "404", description = "RUC no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<SunatResponse> consultarRuc(
            @Parameter(description = "Número de RUC de 11 dígitos", example = "20131312955")
            @PathVariable String ruc) {
        
        try {
            SunatResponse response = sunatService.consultarRuc(ruc);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().build();
        }
    }
}