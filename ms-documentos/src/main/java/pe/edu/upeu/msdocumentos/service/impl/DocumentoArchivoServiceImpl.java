package pe.edu.upeu.msdocumentos.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;       
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.upeu.msdocumentos.dao.DocumentoArchivoDao;
import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.service.DocumentoArchivoService;
import pe.edu.upeu.msdocumentos.domain.enums.DocumentType;
import pe.edu.upeu.msdocumentos.dto.RegistrarEntregaRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentoArchivoServiceImpl implements DocumentoArchivoService {

    private final DocumentoArchivoDao dao;
    private final RestClient.Builder restClientBuilder;
    private static final long MAX_BYTES = 20L * 1024 * 1024; // 20 MB
    private static final Set<String> ALLOWED_EXT = Set.of("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");
    private static final Set<String> ALLOWED_MIME = Set.of(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain"
    );

    @Override
    public String upload(MultipartFile file, Map<String, Object> metadata) throws IOException {
        validateFile(file);
        try (InputStream is = file.getInputStream()) {
            if (metadata == null) metadata = new java.util.HashMap<>();
            metadata.putIfAbsent("originalName", file.getOriginalFilename());
            metadata.put("documentType", classify(file.getContentType()).name());
            buildPracticaKeyIfPossible(metadata);
            String id = dao.store(is, file.getOriginalFilename(), file.getContentType(), metadata);
            tryNotifyPracticas(metadata, id, file.getOriginalFilename(), file.getContentType(), file.getSize());
            return id;
        }
    }

    @Override
    public String store(byte[] content, String filename, String contentType, Map<String, Object> metadata) throws IOException {
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("Contenido vacío o no proporcionado");
        }
        if (content.length > MAX_BYTES) {
            throw new IllegalArgumentException("El archivo excede el máximo permitido de 20 MB");
        }
        if (metadata == null) metadata = new java.util.HashMap<>();
        metadata.putIfAbsent("originalName", filename);
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }
        try (InputStream is = new java.io.ByteArrayInputStream(content)) {
            buildPracticaKeyIfPossible(metadata);
            String id = dao.store(is, filename, contentType, metadata);
            tryNotifyPracticas(metadata, id, filename, contentType, (long) content.length);
            return id;
        }
    }

    @Override
    public DocumentoArchivoInfo getInfo(String id) {
        return dao.findInfoById(id).orElse(null);
    }

    @Override
    public List<DocumentoArchivoInfo> listAll() {
        return dao.findAll();
    }

    @Override
    public byte[] download(String id) throws IOException {
        try (InputStream is = dao.openStreamById(id).orElse(null)) {
            if (is == null) return null;
            return is.readAllBytes();
        }
    }

    @Override
    public void delete(String id) {
        dao.deleteById(id);
    }

    @Override
    public java.util.Optional<InputStream> openStream(String id) {
        return dao.openStreamById(id);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacÃ­o o no proporcionado");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("El archivo excede el mÃ¡ximo permitido de 20 MB");
        }
        String original = file.getOriginalFilename();
        String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        String mime = file.getContentType() != null ? file.getContentType() : "";
        if (!ALLOWED_EXT.contains(ext) || (!mime.isBlank() && !ALLOWED_MIME.contains(mime))) {
            throw new IllegalArgumentException("Tipo de archivo no permitido. Solo documentos: pdf, doc(x), xls(x), ppt(x), txt");
        }
    }

    private DocumentType classify(String mime) {
        if (mime == null) return DocumentType.OTHER;
        switch (mime) {
            case "application/pdf": return DocumentType.PDF;
            case "application/msword":
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document": return DocumentType.WORD;
            case "application/vnd.ms-excel":
            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": return DocumentType.EXCEL;
            case "application/vnd.ms-powerpoint":
            case "application/vnd.openxmlformats-officedocument.presentationml.presentation": return DocumentType.POWERPOINT;
            case "text/plain": return DocumentType.TEXT;
            default: return DocumentType.OTHER;
        }
    }

    // PaginaciÃ³n y filtros
    @Override
    public List<DocumentoArchivoInfo> listPaged(int page, int size) {
        return dao.listPaged(page, size);
    }

    @Override
    public List<DocumentoArchivoInfo> listByType(DocumentType type, int page, int size) {
        // Estrategia simple: paginar primero y filtrar (para grandes volÃºmenes se puede optimizar con metadata y Query)
        List<DocumentoArchivoInfo> pageData = dao.listPaged(page, size);
        if (type == null) return pageData;
        return pageData.stream().filter(i -> i != null && type.equals(i.getType())).toList();
    }

    @Override
    public long count() {
        return dao.count();
    }

    // --- Búsqueda por metadatos ---
    @Override
    public java.util.Optional<DocumentoArchivoInfo> findOneByMetadata(String key, Object value) {
        return dao.findOneByMetadata(key, value);
    }

    @Override
    public byte[] downloadByMetadata(String key, Object value) throws IOException {
        try (InputStream is = dao.openStreamByMetadata(key, value).orElse(null)) {
            if (is == null) return null;
            return is.readAllBytes();
        }
    }

    // Búsqueda por múltiples metadatos
    @Override
    public List<DocumentoArchivoInfo> findAllByMetadata(Map<String, Object> metadataFilters) {
        return dao.findAllByMetadata(metadataFilters);
    }

    @Override
    public java.util.Optional<DocumentoArchivoInfo> findLatestByMetadata(Map<String, Object> metadataFilters) {
        return dao.findLatestByMetadata(metadataFilters);
    }

    // Notificar a ms-practicas si contamos con metadatos mínimos
    private void tryNotifyPracticas(Map<String, Object> metadata, String archivoId, String filename, String contentType, Long sizeBytes) {
        try {
            if (metadata == null) return;
            Object practicaIdObj = metadata.get("practicaId");
            Object pasoIdObj = metadata.get("pasoId");
            Object tipoObj = metadata.get("tipoDocumento");
            if (practicaIdObj == null || tipoObj == null) return;

            Long practicaId = toLong(practicaIdObj);
            String tipoDocumento = String.valueOf(tipoObj);
            if (practicaId == null || tipoDocumento.isBlank()) return;

            RegistrarEntregaRequest body = new RegistrarEntregaRequest();
            body.setTipoDocumento(tipoDocumento);
            body.setArchivoId(archivoId);
            body.setFilename(filename);
            body.setContentType(contentType);
            body.setSizeBytes(sizeBytes);

            String auth = metadata.get("authorization") != null ? String.valueOf(metadata.get("authorization")) : null;
            // Si tenemos pasoId, usar el endpoint específico por ID
            Long pasoId = toLong(pasoIdObj);
            if (pasoId != null) {
                RestClient.RequestBodySpec req = restClientBuilder.build()
                    .post()
                    .uri("http://ms-practicas/api/practicas/{practicaId}/pasos/{pasoId}/documentos", practicaId, pasoId);
                if (auth != null && auth.startsWith("Bearer ")) {
                    req = req.header(HttpHeaders.AUTHORIZATION, auth);
                }
                req.body(body)
                   .retrieve()
                   .toBodilessEntity();
                log.info("Notificado ms-practicas por pasoId: practicaId={}, pasoId={}, tipo={}", practicaId, pasoId, tipoDocumento);
                return;
            }

            // Fallback: sin pasoId, notificar por nombrecorto (tipoDocumento)
            RestClient.RequestBodySpec req = restClientBuilder.build()
                .post()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("ms-practicas")
                        .path("/api/practicas/{practicaId}/pasos/documentos")
                        .queryParam("nombrecorto", tipoDocumento)
                        .build(practicaId));
            if (auth != null && auth.startsWith("Bearer ")) {
                req = req.header(HttpHeaders.AUTHORIZATION, auth);
            }
            req.body(body)
               .retrieve()
               .toBodilessEntity();
            log.info("Notificado ms-practicas por nombrecorto: practicaId={}, nombrecorto={}", practicaId, tipoDocumento);
        } catch (Exception e) {
            log.warn("No se pudo notificar a ms-practicas sobre la entrega del archivo {}: {}", archivoId, e.getMessage());
        }
    }

    private Long toLong(Object o) {
        try {
            if (o instanceof Number) return ((Number)o).longValue();
            return Long.parseLong(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }

    private void buildPracticaKeyIfPossible(Map<String, Object> metadata) {
        try {
            Object practicaIdObj = metadata.get("practicaId");
            Object pasoIdObj = metadata.get("pasoId");
            Object tipoObj = metadata.get("tipoDocumento");
            Object codigoObj = metadata.get("codigoEstudiante");
            if (practicaIdObj == null || pasoIdObj == null || tipoObj == null || codigoObj == null) return;
            Long practicaId = toLong(practicaIdObj);
            Long pasoId = toLong(pasoIdObj);
            String tipo = String.valueOf(tipoObj);
            String codigo = String.valueOf(codigoObj);
            if (practicaId == null || pasoId == null || tipo.isBlank() || codigo.isBlank()) return;
            String composite = codigo + ":" + practicaId + ":" + pasoId + ":" + tipo;
            metadata.put("practicaKey", composite);
        } catch (Exception ignore) {}
    }
}

