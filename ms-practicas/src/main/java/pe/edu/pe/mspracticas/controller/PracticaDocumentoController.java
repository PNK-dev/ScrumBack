package pe.edu.pe.mspracticas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.mspracticas.domain.PracticaDocumento;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.domain.DocumentoEntrega;
import pe.edu.pe.mspracticas.dto.RegistrarEntregaRequest;
import pe.edu.pe.mspracticas.dto.PendienteItemResponse;
import pe.edu.pe.mspracticas.enums.DocumentoEstado;
import pe.edu.pe.mspracticas.service.DocumentoWorkflowService;
import pe.edu.pe.mspracticas.repository.PasosxPPPRepository;
import pe.edu.pe.mspracticas.repository.DocumentoEntregaRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PracticaDocumentoController {

    private final DocumentoWorkflowService docService;
    private final PasosxPPPRepository pasosxPPPRepository;
    private final DocumentoEntregaRepository documentoEntregaRepository;

    @PostMapping("/practicas/{practicaId}/pasos/{pasoId}/documentos")
    public ResponseEntity<PracticaDocumento> registrar(@PathVariable("practicaId") Long practicaId,
                                                       @PathVariable("pasoId") Long pasoId,
                                                       @RequestBody RegistrarEntregaRequest req) {
        // Convertir String a enum DocumentoTipo
        pe.edu.pe.mspracticas.enums.DocumentoTipo tipoEnum = null;
        if (req.getTipoDocumento() != null && !req.getTipoDocumento().isBlank()) {
            try {
                tipoEnum = pe.edu.pe.mspracticas.enums.DocumentoTipo.valueOf(req.getTipoDocumento().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Si no es un enum válido, dejarlo null o manejar el error
            }
        }
        
        PracticaDocumento saved = docService.registrarEntrega(
                practicaId,
                pasoId,
                tipoEnum,
                req.getArchivoId(),
                req.getFilename(),
                req.getContentType(),
                req.getSizeBytes()
        );
        
        // Guardar también en DocumentoEntrega con toda la información adicional
        try {
            Optional<PasosxPPP> opt = pasosxPPPRepository
                    .findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_IdPasos(practicaId, pasoId);
            if (opt.isPresent()) {
                PasosxPPP pxp = opt.get();
                pxp.setPdfId(req.getArchivoId());
                pasosxPPPRepository.save(pxp);
                
                DocumentoEntrega documento = new DocumentoEntrega();
                documento.setPasosxPPP(pxp);
                documento.setArchivoId(req.getArchivoId());
                documento.setTipoDocumento(req.getTipoDocumento());
                documento.setFilename(req.getFilename());
                documento.setContentType(req.getContentType());
                documento.setSizeBytes(req.getSizeBytes());
                documento.setNumeroCarta(req.getNumeroCarta());
                documento.setDestinatarioEmpresa(req.getDestinatarioEmpresa());
                documento.setDestinatarioNombre(req.getDestinatarioNombre());
                documento.setDestinatarioCargo(req.getDestinatarioCargo());
                documento.setAlumnoCodigo(req.getAlumnoCodigo());
                documento.setMetadata(req.getMetadata());
                documentoEntregaRepository.save(documento);
            }
        } catch (Exception e) {
            // Log pero no fallar el request principal
            e.printStackTrace();
        }
        
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/practicas/{practicaId}/pasos/{pasoId}/documentos")
    public ResponseEntity<List<PracticaDocumento>> listar(@PathVariable("practicaId") Long practicaId,
                                                          @PathVariable("pasoId") Long pasoId) {
        List<PracticaDocumento> items = docService.listarEntregas(practicaId, pasoId);
        if (items.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @PatchMapping("/practicas/{practicaId}/documentos/{docId}/estado")
    public ResponseEntity<PracticaDocumento> actualizarEstado(@PathVariable("practicaId") Long practicaId,
                                                              @PathVariable("docId") Long docId,
                                                              @RequestParam("estado") DocumentoEstado estado,
                                                              @RequestParam(value = "observacion", required = false) String observacion) {
        PracticaDocumento updated = docService.actualizarEstado(docId, estado, observacion);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @GetMapping("/practicas/{practicaId}/pasos/{pasoId}/pendientes")
    public ResponseEntity<List<PendienteItemResponse>> pendientes(@PathVariable("practicaId") Long practicaId,
                                                                  @PathVariable("pasoId") Long pasoId) {
        var items = docService.calcularPendientes(practicaId, pasoId)
                .stream()
                .map(pi -> new PendienteItemResponse(pi.tipoDocumento, pi.minimo, pi.aprobados, pi.faltantes))
                .toList();
        if (items.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @GetMapping("/practicas/{practicaId}/documentos/vencidos")
    public ResponseEntity<List<PracticaDocumento>> vencidos(@PathVariable("practicaId") Long practicaId) {
        var items = docService.listarVencidos(practicaId);
        if (items.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }
}
