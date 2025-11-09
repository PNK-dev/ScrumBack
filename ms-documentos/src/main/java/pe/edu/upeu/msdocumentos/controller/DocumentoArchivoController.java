package pe.edu.upeu.msdocumentos.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.client.RestClient;

import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.domain.enums.DocumentType;
import pe.edu.upeu.msdocumentos.service.DocumentoArchivoService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
@Slf4j
public class DocumentoArchivoController {

    private final DocumentoArchivoService service;
    private final RestClient.Builder restClientBuilder;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "practicaId", required = false) Long practicaId,
            @RequestParam(value = "pasoId", required = false) Long pasoId,
            @RequestParam(value = "tipoDocumento", required = false) String tipoDocumento
    ) {
        try {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("originalName", file.getOriginalFilename());
            // Validar y adjuntar parámetros seguros
            if (practicaId != null) metadata.put("practicaId", practicaId);
            if (pasoId != null) metadata.put("pasoId", pasoId);
            if (tipoDocumento != null && !tipoDocumento.isBlank()) {
                String td = tipoDocumento.trim().toUpperCase();
                if (!td.matches("^[A-Z_]{3,50}$")) {
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("error", "tipoDocumento inválido");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
                }
                metadata.put("tipoDocumento", td);
            }
            // Derivar codigoEstudiante desde ms-usuarios usando el token
            if (authorization != null && authorization.startsWith("Bearer ")) {
                try {
                    Map<String, Object> me = restClientBuilder.build()
                        .get()
                        .uri("http://ms-usuarios/api/me")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .retrieve()
                        .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>(){});
                    if (me != null && me.get("codigo") != null) {
                        metadata.put("codigoEstudiante", String.valueOf(me.get("codigo")));
                    }
                } catch (Exception ignore) {
                }
            }
            // Propagar Authorization hacia la notificación interna
            metadata.put("authorization", authorization);
            String id = service.upload(file, metadata);
            Map<String, Object> resp = new HashMap<>();
            resp.put("id", id);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
        } catch (IOException e) {
            log.error("Error subiendo archivo", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Endpoint específico para Carta de Presentación: fija tipoDocumento=CARTA_PRESENTACION, requiere practicaId
    @PostMapping(value = "/upload/carta-presentacion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadCartaPresentacion(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "practicaId") Long practicaId
    ) {
        try {
            if (practicaId == null) {
                Map<String, Object> resp = new HashMap<>();
                resp.put("error", "practicaId es requerido");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
            }
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("originalName", file.getOriginalFilename());
            metadata.put("practicaId", practicaId);
            metadata.put("tipoDocumento", "CARTA_PRESENTACION");
            if (authorization != null) {
                metadata.put("authorization", authorization);
            }
            // Derivar codigoEstudiante desde ms-usuarios usando el token (best-effort)
            if (authorization != null && authorization.startsWith("Bearer ")) {
                try {
                    Map<String, Object> me = restClientBuilder.build()
                        .get()
                        .uri("http://ms-usuarios/api/me")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .retrieve()
                        .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>(){});
                    if (me != null && me.get("codigo") != null) {
                        metadata.put("codigoEstudiante", String.valueOf(me.get("codigo")));
                    }
                } catch (Exception ignore) {
                }
            }
            String id = service.upload(file, metadata);
            Map<String, Object> resp = new HashMap<>();
            resp.put("id", id);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
        } catch (IOException e) {
            log.error("Error subiendo carta de presentación", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "type", required = false) String type
    ) {
        List<DocumentoArchivoInfo> items;
        if (type != null && !type.isBlank()) {
            DocumentType t;
            try { t = DocumentType.valueOf(type.toUpperCase()); }
            catch (Exception e) { t = null; }
            items = service.listByType(t, page, size);
        } else {
            items = service.listPaged(page, size);
        }
        long total = service.count();
        Map<String, Object> resp = new HashMap<>();
        resp.put("items", items);
        resp.put("page", page);
        resp.put("size", size);
        resp.put("total", total);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentoArchivoInfo> info(@PathVariable String id) {
        DocumentoArchivoInfo info = service.getInfo(id);
        if (info == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(info);
    }

    @GetMapping(value = "/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable String id) {
        try {
            byte[] data = service.download(id);
            if (data == null) return ResponseEntity.notFound().build();
            DocumentoArchivoInfo info = service.getInfo(id);
            MediaType mt = MediaType.APPLICATION_OCTET_STREAM;
            if (info != null && info.getContentType() != null) {
                try { mt = MediaType.parseMediaType(info.getContentType()); } catch (Exception ignored) {}
            }
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + (info != null ? info.getFilename() : (id+".bin")))
                .contentType(mt)
                .body(data);
        } catch (IOException e) {
            log.error("Error descargando archivo", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

