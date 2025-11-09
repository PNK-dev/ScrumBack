package pe.edu.pe.mspracticas.dto;

import lombok.Data;
import java.util.Map;

@Data
public class RegistrarEntregaRequest {
    private String tipoDocumento;  // Cambiado a String para mayor compatibilidad
    private String archivoId;
    private String filename;
    private String contentType;
    private Long sizeBytes;

    // Campos opcionales adicionales (útiles para CARTA_PRESENTACION u otros)
    private String numeroCarta;
    private String destinatarioEmpresa;
    private String destinatarioNombre;
    private String destinatarioCargo;
    private String alumnoCodigo;

    // Metadatos libres por si se requieren más atributos sin cambiar el contrato
    private Map<String, Object> metadata;
}
