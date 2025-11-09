package pe.edu.pe.mspracticas.dto;

import java.time.LocalDate;

import lombok.Data;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;

@Data
public class UpsertPasoDocumentoRequest {
    private DocumentoTipo tipoDocumento;
    private Integer minimo;
    private Integer maximo;
    private LocalDate fechaLimite;
    private Integer diasDespuesInicio;
    private Integer diasAntesFin;
    private Boolean obligatorio;
    private Boolean activo;
    private Boolean permitirReapertura;
}
