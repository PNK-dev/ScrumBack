package pe.edu.upeu.msdocumentos.dto;

import lombok.Data;

@Data
public class RegistrarEntregaRequest {
    private String tipoDocumento; // Debe coincidir con enum de ms-practicas
    private String archivoId;
    private String filename;
    private String contentType;
    private Long sizeBytes;
}
