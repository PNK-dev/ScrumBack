package pe.edu.pe.mspracticas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pe.mspracticas.domain.Empresa;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.events.EmpresaEvent;
import pe.edu.pe.mspracticas.repository.EmpresaRepository;

import java.util.Optional;

@Service
public class EmpresaSyncService {

    private final EmpresaRepository empresaRepository;

    public EmpresaSyncService(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Transactional
    public void upsertFromEvent(EmpresaEvent ev) {
        if (ev == null || ev.getRuc() == null) return;
        Optional<Empresa> existing = empresaRepository.findByRuc(ev.getRuc());
        Empresa e = existing.orElseGet(Empresa::new);
        e.setRuc(ev.getRuc());
        e.setNombre(ev.getRazonSocial());
        e.setEmail(ev.getCorreo());
        e.setEstado(mapEstado(ev.getEstado()));
        empresaRepository.save(e);
    }

    @Transactional
    public void deleteByRuc(String ruc) {
        if (ruc == null) return;
        empresaRepository.findByRuc(ruc).ifPresent(empresaRepository::delete);
    }

    private Estado mapEstado(String estadoStr) {
        if (estadoStr == null) return null;
        return "1".equals(estadoStr) ? Estado.ACTIVO : Estado.INACTIVO;
    }
}
