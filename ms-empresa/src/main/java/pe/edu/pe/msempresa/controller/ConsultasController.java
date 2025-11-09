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
import pe.edu.pe.msempresa.dto.SunatResponse;
import pe.edu.pe.msempresa.service.ReniecService;
import pe.edu.pe.msempresa.service.SunatService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor
@Tag(name = "Consultas Generales", description = "API para consultas combinadas de SUNAT y RENIEC")
public class ConsultasController {

    private final SunatService sunatService;
    private final ReniecService reniecService;

    @GetMapping("/documento/{documento}")
    @Operation(summary = "Consultar documento", description = "Consulta automática por RUC (11 dígitos) o DNI (8 dígitos)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documento encontrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Documento inválido"),
            @ApiResponse(responseCode = "404", description = "Documento no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Map<String, Object>> consultarDocumento(
            @Parameter(description = "Número de documento (8 dígitos para DNI, 11 para RUC)", example = "12345678")
            @PathVariable String documento) {
        
        try {
            Map<String, Object> response = new HashMap<>();
            
            if (documento.matches("\\d{8}")) {
                // Es un DNI
                ReniecResponse reniecResponse = reniecService.consultarDni(documento);
                response.put("tipo", "DNI");
                response.put("data", reniecResponse);
            } else if (documento.matches("\\d{11}")) {
                // Es un RUC
                SunatResponse sunatResponse = sunatService.consultarRuc(documento);
                response.put("tipo", "RUC");
                response.put("data", sunatResponse);
            } else {
                return ResponseEntity.badRequest().build();
            }
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Health Check", description = "Verifica el estado de las APIs externas")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> status = new HashMap<>();
        status.put("service", "ms-empresa");
        status.put("status", "UP");
        status.put("sunat_api", "CONFIGURED");
        status.put("reniec_api", "CONFIGURED");
        return ResponseEntity.ok(status);
    }
}