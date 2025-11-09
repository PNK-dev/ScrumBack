package pe.edu.pe.mspracticas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.mspracticas.domain.PasoDocumento;
import pe.edu.pe.mspracticas.dto.UpsertPasoDocumentoRequest;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;
import pe.edu.pe.mspracticas.service.DocumentoWorkflowService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PasoDocumentoController {

    private final DocumentoWorkflowService docService;

    @PostMapping("/pasos/{pasoId}/requisitos")
    public ResponseEntity<PasoDocumento> upsert(@PathVariable("pasoId") Long pasoId,
                                                @RequestBody UpsertPasoDocumentoRequest req) {
        PasoDocumento saved = docService.upsertRequisito(
                pasoId,
                req.getTipoDocumento(),
                req.getMinimo(),
                req.getMaximo(),
                req.getFechaLimite(),
                req.getDiasDespuesInicio(),
                req.getDiasAntesFin(),
                req.getObligatorio(),
                req.getActivo(),
                req.getPermitirReapertura()
        );
        return new ResponseEntity<>(saved, HttpStatus.OK);
    }

    @GetMapping("/practicas/{practicaId}/pasos/{pasoId}/requisitos")
    public ResponseEntity<List<PasoDocumento>> listar(@PathVariable("practicaId") Long practicaId,
                                                      @PathVariable("pasoId") Long pasoId) {
        // practicaId se reserva por si necesitamos calcular deadlines relativos en respuesta
        List<PasoDocumento> requisitos = docService.listarRequisitos(pasoId);
        if (requisitos.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(requisitos, HttpStatus.OK);
    }

    @PostMapping("/pasos/{pasoId}/requisitos/{tipo}/reabrir")
    public ResponseEntity<PasoDocumento> reabrir(@PathVariable("pasoId") Long pasoId,
                                                 @PathVariable("tipo") DocumentoTipo tipo,
                                                 @RequestParam(value = "permitir", required = false) Boolean permitir) {
        PasoDocumento updated = docService.reabrirPorTipo(pasoId, tipo, permitir);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}
