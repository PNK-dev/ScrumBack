package pe.edu.upeu.msdocumentos.service;

import java.io.IOException; 
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.domain.enums.DocumentType;

public interface DocumentoArchivoService {
    String upload(MultipartFile file, Map<String, Object> metadata) throws IOException;
    String store(byte[] content, String filename, String contentType, Map<String, Object> metadata) throws IOException;
    DocumentoArchivoInfo getInfo(String id);
    List<DocumentoArchivoInfo> listAll();
    byte[] download(String id) throws IOException;
    Optional<InputStream> openStream(String id);
    void delete(String id);

    // Paginación y filtros
    List<DocumentoArchivoInfo> listPaged(int page, int size);
    List<DocumentoArchivoInfo> listByType(DocumentType type, int page, int size);
    long count();

    // Búsqueda por metadatos
    Optional<DocumentoArchivoInfo> findOneByMetadata(String key, Object value);
    byte[] downloadByMetadata(String key, Object value) throws IOException;

    // Búsqueda por múltiples metadatos
    List<DocumentoArchivoInfo> findAllByMetadata(Map<String, Object> metadataFilters);
    Optional<DocumentoArchivoInfo> findLatestByMetadata(Map<String, Object> metadataFilters);
}

