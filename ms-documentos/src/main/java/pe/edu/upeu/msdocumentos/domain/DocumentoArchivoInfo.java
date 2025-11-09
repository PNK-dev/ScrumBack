package pe.edu.upeu.msdocumentos.domain;

import java.util.Date;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.upeu.msdocumentos.domain.enums.DocumentType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoArchivoInfo {
    private String id;            // GridFS id
    private String filename;
    private String contentType;
    private long length;
    private Date uploadDate;
    private Map<String, Object> metadata;
    private DocumentType type;    // Tipo clasificado
}

