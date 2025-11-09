package pe.edu.upeu.msdocumentos.dao.impl;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import pe.edu.upeu.msdocumentos.dao.DocumentoArchivoDao;
import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.repository.DocumentoArchivoRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class DocumentoArchivoDaoImpl implements DocumentoArchivoDao {

    private final DocumentoArchivoRepository repository;

    @Override
    public String store(InputStream content, String filename, String contentType, Map<String, Object> metadata) {
        return repository.store(content, filename, contentType, metadata);
    }

    @Override
    public Optional<DocumentoArchivoInfo> findInfoById(String id) {
        return repository.findInfoById(id);
    }

    @Override
    public List<DocumentoArchivoInfo> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<InputStream> openStreamById(String id) {
        return repository.openStreamById(id);
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    @Override
    public List<DocumentoArchivoInfo> listPaged(int page, int size) {
        return repository.listPaged(page, size);
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public Optional<DocumentoArchivoInfo> findOneByMetadata(String key, Object value) {
        return repository.findOneByMetadata(key, value);
    }

    @Override
    public Optional<InputStream> openStreamByMetadata(String key, Object value) {
        return repository.openStreamByMetadata(key, value);
    }

    @Override
    public List<DocumentoArchivoInfo> findAllByMetadata(Map<String, Object> metadataFilters) {
        return List.of();
    }

    @Override
    public Optional<DocumentoArchivoInfo> findLatestByMetadata(Map<String, Object> metadataFilters) {
        return Optional.empty();
    }
}

