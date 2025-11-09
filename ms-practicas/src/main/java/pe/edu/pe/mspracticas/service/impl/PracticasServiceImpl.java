package pe.edu.pe.mspracticas.service.impl;

import pe.edu.pe.mspracticas.dao.PracticasDao;
import pe.edu.pe.mspracticas.domain.Practicas;
import pe.edu.pe.mspracticas.service.PracticasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.edu.pe.mspracticas.enums.EstadoPracticas;
import java.util.List;
import java.util.Optional;
import pe.edu.pe.mspracticas.service.PasosxPPPService;
import pe.edu.pe.mspracticas.repository.PracticasRepository;

@Service
public class PracticasServiceImpl implements PracticasService {

    @Autowired
    private PracticasDao practicasDao;

    @Autowired
    private PasosxPPPService pasosxPPPService;

    @Autowired
    private PracticasRepository practicasRepository;

    @Override
    public Practicas create(Practicas practicas) {
        // Regla de negocio: sólo permitir nueva práctica si NO existen prácticas en estados no permitidos
        // Permitidos para iniciar otra: FINALIZADO, SUSPENDIDO, PORVALIDAR
        // Bloquear si existe ACTIVO u OBSERVADO o estado NULL (incompletas)
        String codigo = practicas != null ? practicas.getCodigoEstudiante() : null;
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalStateException("Se requiere codigoEstudiante del usuario autenticado");
        }

        java.util.List<EstadoPracticas> noPermitidos = java.util.List.of(
            EstadoPracticas.ACTIVO,
            EstadoPracticas.OBSERVADO
        );
        boolean existeAbierta = practicasRepository.existsByCodigoEstudianteAndEstadoIn(codigo, noPermitidos)
                || practicasRepository.existsByCodigoEstudianteAndEstadoIsNull(codigo);
        if (existeAbierta) {
            throw new IllegalStateException("Ya existe una práctica abierta o pendiente para este estudiante");
        }

        // Estado inicial por defecto si no viene
        if (practicas.getEstado() == null) {
            practicas.setEstado(EstadoPracticas.PORVALIDAR);
        }

        Practicas created = practicasDao.create(practicas);
        try { if (created != null && created.getIdPracticas() != null) pasosxPPPService.initializeForPracticas(created.getIdPracticas()); } catch (Exception ignore) {}
        return created;
    }

    @Override
    public Practicas update(Practicas practicas) {
        return practicasDao.update(practicas);
    }

    @Override
    public void delete(Long id) {
        practicasDao.delete(id);
    }

    @Override
    public Optional<Practicas> read(Long id) {
        return practicasDao.read(id);
    }

    @Override
    public List<Practicas> readAll() {
        return practicasDao.readAll();
    }

    @Override
    public List<Practicas> findByEstado(EstadoPracticas estado) {
        return practicasDao.findByEstado(estado);
    }
}