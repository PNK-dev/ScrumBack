package pe.edu.pe.mspracticas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pe.mspracticas.domain.Empresa;
import pe.edu.pe.mspracticas.domain.Pasos;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.domain.Practicas;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.enums.EstadoPracticas;
import pe.edu.pe.mspracticas.events.EmpresaEvent;
import pe.edu.pe.mspracticas.repository.EmpresaRepository;
import pe.edu.pe.mspracticas.repository.PasosRepository;
import pe.edu.pe.mspracticas.repository.PasosxPPPRepository;
import pe.edu.pe.mspracticas.repository.PracticasRepository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class SelectionWorkflowService {

    private final EmpresaRepository empresaRepository;
    private final PracticasRepository practicasRepository;
    private final PasosRepository pasosRepository;
    private final PasosxPPPRepository pasosxPPPRepository;

    public SelectionWorkflowService(EmpresaRepository empresaRepository,
                                    PracticasRepository practicasRepository,
                                    PasosRepository pasosRepository,
                                    PasosxPPPRepository pasosxPPPRepository) {
        this.empresaRepository = empresaRepository;
        this.practicasRepository = practicasRepository;
        this.pasosRepository = pasosRepository;
        this.pasosxPPPRepository = pasosxPPPRepository;
    }

    @Transactional
    public void onEmpresaSelected(EmpresaEvent event) {
        // Asegurar que la empresa existe (ya fue upsert por el listener antes de entrar aquí)
        Empresa empresa = empresaRepository.findByRuc(event.getRuc())
                .orElseThrow(() -> new IllegalArgumentException("Empresa no encontrada para ruc=" + event.getRuc()));

        String codigo = event.getCodigoEstudiante();
        // Buscar práctica existente en curso (priorizar ACTIVO/OBSERVADO/PORVALIDAR)
        Practicas practicas = null;
        if (codigo != null && !codigo.isBlank()) {
            List<Practicas> existentes = practicasRepository.findByCodigoEstudianteOrderByFechaSolicitudDesc(codigo);
            if (existentes != null && !existentes.isEmpty()) {
                for (Practicas p : existentes) {
                    if (p.getEstado() == EstadoPracticas.ACTIVO || p.getEstado() == EstadoPracticas.OBSERVADO || p.getEstado() == EstadoPracticas.PORVALIDAR) {
                        practicas = p;
                        break;
                    }
                }
            }
        }

        if (practicas == null) {
            return;
        }

        // Asociar empresa si no está ya asociada (idempotente)
        boolean yaAsociada = practicas.getEmpresas().stream().anyMatch(e -> e.getIdEmpresa() != null && e.getIdEmpresa().equals(empresa.getIdEmpresa()));
        if (!yaAsociada) {
            practicas.getEmpresas().add(empresa);
            practicasRepository.save(practicas);
        }
    }
}
