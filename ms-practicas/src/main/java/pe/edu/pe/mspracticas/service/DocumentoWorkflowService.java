package pe.edu.pe.mspracticas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.pe.mspracticas.domain.PasoDocumento;
import pe.edu.pe.mspracticas.domain.Pasos;
import pe.edu.pe.mspracticas.domain.PracticaDocumento;
import pe.edu.pe.mspracticas.domain.Practicas;
import pe.edu.pe.mspracticas.enums.DocumentoEstado;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;
import pe.edu.pe.mspracticas.repository.PasoDocumentoRepository;
import pe.edu.pe.mspracticas.repository.PasosRepository;
import pe.edu.pe.mspracticas.repository.PracticaDocumentoRepository;
import pe.edu.pe.mspracticas.repository.PracticasRepository;

@Service
@RequiredArgsConstructor
public class DocumentoWorkflowService {

    private final PracticasRepository practicasRepository;
    private final PasosRepository pasosRepository;
    private final PasoDocumentoRepository pasoDocumentoRepository;
    private final PracticaDocumentoRepository practicaDocumentoRepository;

    public List<PasoDocumento> listarRequisitos(Long pasoId) {
        return pasoDocumentoRepository.findByPaso_IdPasos(pasoId);
    }

    @Transactional
    public PasoDocumento upsertRequisito(Long pasoId,
                                         DocumentoTipo tipo,
                                         Integer minimo,
                                         Integer maximo,
                                         LocalDate fechaLimite,
                                         Integer diasDespuesInicio,
                                         Integer diasAntesFin,
                                         Boolean obligatorio,
                                         Boolean activo,
                                         Boolean permitirReapertura) {
        Pasos paso = pasosRepository.findById(pasoId)
                .orElseThrow(() -> new IllegalArgumentException("Paso no encontrado"));

        PasoDocumento req = pasoDocumentoRepository
                .findByPaso_IdPasosAndTipoDocumento(pasoId, tipo)
                .orElseGet(() -> {
                    PasoDocumento n = new PasoDocumento();
                    n.setPaso(paso);
                    n.setTipoDocumento(tipo);
                    return n;
                });

        if (minimo != null) req.setMinimo(minimo);
        req.setMaximo(maximo);
        req.setFechaLimite(fechaLimite);
        req.setDiasDespuesInicio(diasDespuesInicio);
        req.setDiasAntesFin(diasAntesFin);
        if (obligatorio != null) req.setObligatorio(obligatorio);
        if (activo != null) req.setActivo(activo);
        if (permitirReapertura != null) req.setPermitirReapertura(permitirReapertura);

        return pasoDocumentoRepository.save(req);
    }

    @Transactional
    public PracticaDocumento registrarEntrega(Long practicaId,
                                              Long pasoId,
                                              DocumentoTipo tipo,
                                              String archivoId,
                                              String filename,
                                              String contentType,
                                              Long sizeBytes) {
        Practicas practica = practicasRepository.findById(practicaId)
                .orElseThrow(() -> new IllegalArgumentException("Práctica no encontrada"));
        Pasos paso = pasosRepository.findById(pasoId)
                .orElseThrow(() -> new IllegalArgumentException("Paso no encontrado"));

        PasoDocumento requisito = pasoDocumentoRepository
                .findByPaso_IdPasosAndTipoDocumento(pasoId, tipo)
                .orElse(null);

        // Validar máximo permitido
        if (requisito != null && requisito.getMaximo() != null) {
            long count = practicaDocumentoRepository
                    .countByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumentoAndEstado(practicaId, pasoId, tipo, DocumentoEstado.ENTREGADO)
                    + practicaDocumentoRepository
                    .countByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumentoAndEstado(practicaId, pasoId, tipo, DocumentoEstado.APROBADO)
                    + practicaDocumentoRepository
                    .countByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumentoAndEstado(practicaId, pasoId, tipo, DocumentoEstado.OBSERVADO);
            if (count >= requisito.getMaximo()) {
                throw new IllegalStateException("Se alcanzó el máximo de entregas para este documento");
            }
        }

        PracticaDocumento pd = new PracticaDocumento();
        pd.setPractica(practica);
        pd.setPaso(paso);
        pd.setTipoDocumento(tipo);
        pd.setArchivoId(archivoId);
        pd.setFilename(filename);
        pd.setContentType(contentType);
        pd.setSizeBytes(sizeBytes);
        pd.setFechaSubida(LocalDateTime.now());

        // Calcular fecha límite efectiva
        LocalDate limite = calcularFechaLimite(requisito, practica);
        pd.setFechaValidaHasta(limite);
        if (limite != null && LocalDate.now().isAfter(limite)) {
            pd.setEstado(DocumentoEstado.VENCIDO);
        } else {
            pd.setEstado(DocumentoEstado.ENTREGADO);
        }

        return practicaDocumentoRepository.save(pd);
    }

    public List<PracticaDocumento> listarEntregas(Long practicaId, Long pasoId) {
        return practicaDocumentoRepository.findByPractica_IdPracticasAndPaso_IdPasos(practicaId, pasoId)
                .stream()
                .sorted(Comparator.comparing(PracticaDocumento::getFechaSubida).reversed())
                .toList();
    }

    @Transactional
    public PracticaDocumento actualizarEstado(Long docId, DocumentoEstado estado, String observacion) {
        PracticaDocumento pd = practicaDocumentoRepository.findById(docId)
                .orElseThrow(() -> new IllegalArgumentException("Documento no encontrado"));
        pd.setEstado(estado);
        if (observacion != null && !observacion.isBlank()) {
            pd.setObservacion(observacion);
        }
        return practicaDocumentoRepository.save(pd);
    }

    private LocalDate calcularFechaLimite(PasoDocumento req, Practicas practica) {
        if (req == null) return null;
        if (req.getFechaLimite() != null) return req.getFechaLimite();
        LocalDate limite = null;
        if (req.getDiasDespuesInicio() != null && practica.getFechaInicio() != null) {
            limite = practica.getFechaInicio().plusDays(req.getDiasDespuesInicio());
        }
        if (req.getDiasAntesFin() != null && practica.getFechaFin() != null) {
            LocalDate candidate = practica.getFechaFin().minusDays(req.getDiasAntesFin());
            if (limite == null || candidate.isBefore(limite)) {
                limite = candidate;
            }
        }
        return limite;
    }

    public static class PendienteItem {
        public DocumentoTipo tipoDocumento;
        public int minimo;
        public long aprobados;
        public int faltantes;
    }

    public List<PendienteItem> calcularPendientes(Long practicaId, Long pasoId) {
        List<PasoDocumento> requisitos = listarRequisitos(pasoId);
        List<PendienteItem> res = new ArrayList<>();
        for (PasoDocumento r : requisitos) {
            long aprob = practicaDocumentoRepository
                    .countByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumentoAndEstado(practicaId, pasoId, r.getTipoDocumento(), DocumentoEstado.APROBADO);
            int falt = Math.max(0, r.getMinimo() - (int)aprob);
            if (falt > 0) {
                PendienteItem pi = new PendienteItem();
                pi.tipoDocumento = r.getTipoDocumento();
                pi.minimo = r.getMinimo();
                pi.aprobados = aprob;
                pi.faltantes = falt;
                res.add(pi);
            }
        }
        return res;
    }

    public List<PracticaDocumento> listarVencidos(Long practicaId) {
        return practicaDocumentoRepository.findByPractica_IdPracticas(practicaId)
                .stream()
                .filter(pd -> pd.getEstado() == DocumentoEstado.VENCIDO)
                .sorted(Comparator.comparing(PracticaDocumento::getFechaSubida).reversed())
                .toList();
    }

    @Transactional
    public PasoDocumento reabrirPorTipo(Long pasoId, DocumentoTipo tipo, Boolean permitir) {
        PasoDocumento req = pasoDocumentoRepository
                .findByPaso_IdPasosAndTipoDocumento(pasoId, tipo)
                .orElseThrow(() -> new IllegalArgumentException("Requisito no encontrado"));
        req.setPermitirReapertura(permitir != null ? permitir : true);
        return pasoDocumentoRepository.save(req);
    }
}
