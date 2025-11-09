package pe.edu.pe.mspracticas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PendienteItemResponse {
    private DocumentoTipo tipoDocumento;
    private int minimo;
    private long aprobados;
    private int faltantes;
}
