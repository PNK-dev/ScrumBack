package pe.edu.upeu.msdocumentos.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.service.DocumentoArchivoService;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
public class ArchivoConsultaController {

    private final DocumentoArchivoService archivoService;
    private final RestClient.Builder restClientBuilder;

    @GetMapping("/search")
    public ResponseEntity<List<DocumentoArchivoInfo>> search(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam("practicaId") Long practicaId,
            @RequestParam(value = "pasoId", required = false) Long pasoId,
            @RequestParam(value = "tipoDocumento", required = false) String tipoDocumento
    ) {
        // Auth opcional para roles no-estudiante; para estudiante es obligatorio
        String codigo = null;
        boolean isStudent = false;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            Map<String, Object> me = restClientBuilder.build()
                    .get()
                    .uri("http://ms-usuarios/api/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>(){});
            if (me != null) {
                Object cod = me.get("codigo");
                if (cod != null) codigo = String.valueOf(cod);
                isStudent = hasStudentRole(me);
            }
        }
        // Si es estudiante, debe venir token válido con codigo
        if (isStudent && (codigo == null || codigo.isBlank())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Map<String, Object> filters = new HashMap<>();
        filters.put("practicaId", practicaId);
        if (pasoId != null) filters.put("pasoId", pasoId);
        if (tipoDocumento != null && !tipoDocumento.isBlank()) filters.put("tipoDocumento", tipoDocumento);
        if (isStudent) filters.put("codigoEstudiante", codigo);

        List<DocumentoArchivoInfo> results = archivoService.findAllByMetadata(filters);
        if (results == null || results.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }

    @GetMapping("/latest/download")
    public ResponseEntity<byte[]> latestDownload(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam("practicaId") Long practicaId,
            @RequestParam(value = "pasoId", required = false) Long pasoId,
            @RequestParam(value = "tipoDocumento", required = false) String tipoDocumento
    ) throws Exception {
        String codigo = null;
        boolean isStudent = false;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            Map<String, Object> me = restClientBuilder.build()
                    .get()
                    .uri("http://ms-usuarios/api/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>(){});
            if (me != null) {
                Object cod = me.get("codigo");
                if (cod != null) codigo = String.valueOf(cod);
                isStudent = hasStudentRole(me);
            }
        }
        if (isStudent && (codigo == null || codigo.isBlank())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Map<String, Object> filters = new HashMap<>();
        filters.put("practicaId", practicaId);
        if (pasoId != null) filters.put("pasoId", pasoId);
        if (tipoDocumento != null && !tipoDocumento.isBlank()) filters.put("tipoDocumento", tipoDocumento);
        if (isStudent) filters.put("codigoEstudiante", codigo);

        Optional<DocumentoArchivoInfo> latest = archivoService.findLatestByMetadata(filters);

        if (latest.isEmpty()) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        DocumentoArchivoInfo info = latest.get();
        byte[] bytes = archivoService.download(info.getId());
        if (bytes == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        String filename = info.getFilename() != null ? info.getFilename() : ("archivo-" + info.getId());
        String contentType = info.getContentType() != null ? info.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String disposition = "attachment; filename*=UTF-8''" + URLEncoder.encode(filename, StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .contentType(MediaType.parseMediaType(contentType))
                .body(bytes);
    }

    private boolean hasStudentRole(Map<String, Object> me) {
        Object roles = me.get("roles");
        if (roles instanceof Collection) {
            for (Object r : (Collection<?>) roles) {
                if (r != null && String.valueOf(r).toUpperCase().contains("ESTUDI")) return true; // ESTUDIANTE
            }
        }
        Object rol = me.get("rol");
        if (rol != null && String.valueOf(rol).toUpperCase().contains("ESTUDI")) return true;
        return false;
    }

    private Long toLong(Object o) {
        try {
            if (o instanceof Number) return ((Number) o).longValue();
            return Long.parseLong(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }
}
