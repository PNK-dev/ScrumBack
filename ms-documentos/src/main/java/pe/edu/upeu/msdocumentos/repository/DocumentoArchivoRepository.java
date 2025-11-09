package pe.edu.upeu.msdocumentos.repository;

import java.io.InputStream;
import java.util.List;
import java.util.Map;   
import java.util.Optional;

import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;

public interface DocumentoArchivoRepository {
    String store(InputStream content, String filename, String contentType, Map<String, Object> metadata);
    Optional<DocumentoArchivoInfo> findInfoById(String id);
    List<DocumentoArchivoInfo> findAll();
    Optional<InputStream> openStreamById(String id);
    void deleteById(String id);

    List<DocumentoArchivoInfo> listPaged(int page, int size);
    long count();

    Optional<DocumentoArchivoInfo> findOneByMetadata(String key, Object value);
    Optional<InputStream> openStreamByMetadata(String key, Object value);

    List<DocumentoArchivoInfo> findAllByMetadata(Map<String, Object> metadataFilters);
    Optional<DocumentoArchivoInfo> findLatestByMetadata(Map<String, Object> metadataFilters);
}

