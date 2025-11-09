package pe.edu.pe.msempresa.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaEvent {
    private String eventType; // EMPRESA_CREATED, EMPRESA_UPDATED, EMPRESA_SELECTED
    private Long idEmpresa;
    private String ruc;
    private String razonSocial;
    private String correo;
    private String estado; // "1" or "0" from ms-empresa
    private String telefono;
    private String direccion;
    private String anio;
    private String logoUrl;
    private Instant occurredAt;
    // Student identifiers for selection use-cases
    private String codigoEstudiante;
    private Integer idEstudiante;
    private String nombreEstudiante;
}
