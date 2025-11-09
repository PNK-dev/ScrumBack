package pe.edu.upeu.msdocumentos.controller;

import java.io.IOException;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;
import pe.edu.upeu.msdocumentos.service.CartaPresentacionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/cartas")
@RequiredArgsConstructor
@Slf4j
public class CartaPresentacionController {

    private final CartaPresentacionService service;

    // CRUD
    @PostMapping
    public ResponseEntity<CartaPresentacion> create(@RequestBody CartaPresentacion carta) {
        CartaPresentacion creada = service.create(carta);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    public ResponseEntity<List<CartaPresentacion>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartaPresentacion> getById(@PathVariable String id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartaPresentacion> update(@PathVariable String id, @RequestBody CartaPresentacion carta) {
        return service.update(id, carta).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // PDF desde ID
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generarPdfPorId(@PathVariable String id) {
        try {
            byte[] pdf = service.generarPdfDesdeId(id);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=carta-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
        } catch (IOException e) {
            log.error("Error generando PDF por ID", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // PDF desde payload directo (personalizable)
    @PostMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generarPdfPorPayload(@RequestBody Map<String, Object> payload) {
        try {
            byte[] pdf = service.generarPdfDesdePayload(payload);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=carta-presentacion.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
        } catch (IOException e) {
            log.error("Error generando PDF por payload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Plantilla base: devuelve un PDF con campos por defecto para previsualización/descarga
    @GetMapping(value = "/plantilla", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> plantilla() {
        try {
            Map<String, Object> tpl = new java.util.LinkedHashMap<>();
            tpl.put("id", null);
            tpl.put("practicaId", null);
            tpl.put("uniNombre", "Universidad Peruana 'X'");
            tpl.put("facultad", "Ingeniería");
            tpl.put("programa", "Ingeniería de Sistemas");
            tpl.put("eslogan", "Formando profesionales con valores");
            tpl.put("numeroCarta", "");
            tpl.put("lugarFecha", "Lima, 01 de Noviembre de 2025");
            tpl.put("destinatarioNombre", "Sr(a). Representante");
            tpl.put("destinatarioCargo", "Gerente de RR.HH.");
            tpl.put("destinatarioEmpresa", "Empresa S.A.");
            tpl.put("alumnoNombre", "Nombre Apellido");
            tpl.put("alumnoCodigo", "202300000");
            tpl.put("alumnoCiclo", "VIII");
            tpl.put("escuelaProfesional", "Escuela Profesional de Ingeniería de Sistemas");
            tpl.put("universidad", "Universidad Peruana 'X'");
            tpl.put("areaPracticas", "Área de TI");
            tpl.put("firmanteNombre", "Dr. Director");
            tpl.put("firmanteCargo", "Director de Escuela");
            tpl.put("firmanteUnidad", "Facultad de Ingeniería");
            tpl.put("firmaImagen", null);
            tpl.put("piePagina", "Av. Universitaria 123 - Lima");

            byte[] pdf = service.generarPdfDesdePayload(tpl);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=carta-plantilla.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (IOException e) {
            log.error("Error generando PDF de plantilla", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/plantilla/html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> plantillaHtml() {
        try {
            org.springframework.core.io.ClassPathResource resource =
                    new org.springframework.core.io.ClassPathResource("templates/carta-presentacion.html");
            try (java.io.InputStream in = resource.getInputStream()) {
                String html = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                return ResponseEntity.ok(html);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo cargar la plantilla HTML");
        }
    }
}

