package pe.edu.upeu.msdocumentos.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import pe.edu.upeu.msdocumentos.dao.CartaPresentacionDao;
import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;
import pe.edu.upeu.msdocumentos.service.CartaPresentacionService;
import pe.edu.upeu.msdocumentos.service.DocumentoArchivoService;
import pe.edu.upeu.msdocumentos.service.mapper.CartaPresentacionMapper;
import pe.edu.upeu.msdocumentos.dto.PracticaInfo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartaPresentacionServiceImpl implements CartaPresentacionService {

    private final CartaPresentacionDao dao;
    private final PdfGeneratorServiceAdapter pdfAdapter;
    private final DocumentoArchivoService archivoService;
    private final RestClient.Builder restClientBuilder;

    @Override
    public CartaPresentacion create(CartaPresentacion carta) {
        carta.setCreatedAt(LocalDateTime.now());

        // Enriquecer desde ms-practicas si se proporcionó practicaId
        if (carta.getPracticaId() != null) {
            try {
                PracticaInfo practica = restClientBuilder.build()
                    .get()
                    .uri("http://ms-practicas/api/practicas/{id}", carta.getPracticaId())
                    .retrieve()
                    .body(PracticaInfo.class);
                if (practica != null && practica.empresas != null && !practica.empresas.isEmpty()) {
                    var empresa = practica.empresas.iterator().next();
                    // Solo completar si faltan
                    if (isBlank(carta.getDestinatarioEmpresa())) {
                        carta.setDestinatarioEmpresa(empresa.nombre);
                    }
                    if (isBlank(carta.getDestinatarioNombre())) {
                        carta.setDestinatarioNombre(empresa.representante);
                    }
                    if (isBlank(carta.getDestinatarioCargo())) {
                        carta.setDestinatarioCargo("GERENTE GENERAL"); // default si no existe cargo en Empresa
                    }
                }
            } catch (Exception e) {
                log.warn("No se pudo enriquecer carta desde ms-practicas (practicaId={}) : {}", carta.getPracticaId(), e.getMessage());
            }
        }
        CartaPresentacion saved = dao.save(carta);
        // Generar y guardar PDF automáticamente (best-effort)
        try {
            Map<String, Object> vars = CartaPresentacionMapper.toTemplateVariables(saved);
            ByteArrayOutputStream baos = pdfAdapter.generar("carta-presentacion", vars);
            byte[] pdf = baos.toByteArray();
            String filename = (saved.getId() != null ? ("carta-" + saved.getId()) : "carta") + ".pdf";
            java.util.Map<String, Object> md = new java.util.HashMap<>();
            md.put("cartaId", saved.getId());
            md.put("numeroCarta", saved.getNumeroCarta());
            md.put("entity", "CartaPresentacion");
            md.put("documentType", pe.edu.upeu.msdocumentos.domain.enums.DocumentType.PDF.name());
            // Metadata para búsquedas y seguridad por PPP/estudiante
            if (saved.getPracticaId() != null) {
                md.put("practicaId", saved.getPracticaId());
                md.put("tipoDocumento", "CARTA_PRESENTACION");
            }
            if (saved.getAlumnoCodigo() != null && !saved.getAlumnoCodigo().isBlank()) {
                md.put("codigoEstudiante", saved.getAlumnoCodigo());
            }
            archivoService.store(pdf, filename, "application/pdf", md);
        } catch (IOException e) {
            log.warn("No se pudo generar/guardar el PDF de la carta {}: {}", saved.getId(), e.getMessage());
        } catch (Exception e) {
            log.warn("Error inesperado al guardar PDF de la carta {}", saved.getId(), e);
        }
        return saved;
    }

    @Override
    public Optional<CartaPresentacion> getById(String id) {
        return dao.findById(id);
    }

    @Override
    public List<CartaPresentacion> getAll() {
        return dao.findAll();
    }

    @Override
    public Optional<CartaPresentacion> update(String id, CartaPresentacion carta) {
        return dao.findById(id).map(existing -> {
            carta.setId(existing.getId());
            carta.setCreatedAt(existing.getCreatedAt());
            return dao.save(carta);
        });
    }

    @Override
    public void delete(String id) {
        dao.deleteById(id);
    }

    @Override
    public byte[] generarPdfDesdeId(String id) throws IOException {
        // 1) Intentar obtener el PDF ya almacenado en la BD no relacional por metadata
        byte[] existing = archivoService.downloadByMetadata("cartaId", id);
        if (existing != null) {
            return existing;
        }

        CartaPresentacion carta = dao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Carta no encontrada"));

        Map<String, Object> vars = CartaPresentacionMapper.toTemplateVariables(carta);
        ByteArrayOutputStream baos = pdfAdapter.generar("carta-presentacion", vars);
        byte[] pdf = baos.toByteArray();

        try {
            String filename = (carta.getId() != null ? ("carta-" + carta.getId()) : "carta") + ".pdf";
            java.util.Map<String, Object> md = new java.util.HashMap<>();
            md.put("cartaId", carta.getId());
            md.put("numeroCarta", carta.getNumeroCarta());
            md.put("entity", "CartaPresentacion");
            md.put("documentType", pe.edu.upeu.msdocumentos.domain.enums.DocumentType.PDF.name());
            if (carta.getPracticaId() != null) {
                md.put("practicaId", carta.getPracticaId());
                md.put("tipoDocumento", "CARTA_PRESENTACION");
            }
            if (carta.getAlumnoCodigo() != null && !carta.getAlumnoCodigo().isBlank()) {
                md.put("codigoEstudiante", carta.getAlumnoCodigo());
            }
            archivoService.store(pdf, filename, "application/pdf", md);
        } catch (Exception e) {
            log.warn("No se pudo almacenar el PDF generado de la carta {}: {}", id, e.getMessage());
        }
        return pdf;
    }

    @Override
    public byte[] generarPdfDesdePayload(Map<String, Object> payload) throws IOException {
        ByteArrayOutputStream baos = pdfAdapter.generar("carta-presentacion", payload);
        return baos.toByteArray();
    }

    // Utilidad local para evitar dependencia externa
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}

