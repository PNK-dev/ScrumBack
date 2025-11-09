package pe.edu.pe.mspracticas.events;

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
    private String eventType; // EMPRESA_CREATED, EMPRESA_UPDATED, EMPRESA_DELETED, EMPRESA_SELECTED
    private Long idEmpresa;
    private String ruc;
    private String razonSocial;
    private String correo;
    private String estado; // "1" or "0"
    private String telefono;
    private String direccion;
    private String anio;
    private String logoUrl;
    private Instant occurredAt;
    private String codigoEstudiante;
    private Integer idEstudiante;
    private String nombreEstudiante;
}
