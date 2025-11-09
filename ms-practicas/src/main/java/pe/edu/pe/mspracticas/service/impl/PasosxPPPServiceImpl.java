package pe.edu.pe.mspracticas.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pe.mspracticas.dao.PasosxPPPDao;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.service.PasosxPPPService;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.repository.PasosRepository;
import pe.edu.pe.mspracticas.repository.PasosxPPPRepository;
import pe.edu.pe.mspracticas.repository.PracticasRepository;
import pe.edu.pe.mspracticas.domain.Pasos;
import pe.edu.pe.mspracticas.domain.Practicas;

@Service
public class PasosxPPPServiceImpl implements PasosxPPPService {

    @Autowired
    private PasosxPPPDao dao;

    @Autowired
    private PasosRepository pasosRepository;

    @Autowired
    private PasosxPPPRepository pasosxPPPRepository;

    @Autowired
    private PracticasRepository practicasRepository;

    @Override
    public PasosxPPP create(PasosxPPP entity) {
        return dao.create(entity);
    }

    @Override
    public PasosxPPP update(PasosxPPP entity) {
        return dao.update(entity);
    }

    @Override
    public void delete(Long id) {
        dao.delete(id);
    }

    @Override
    public Optional<PasosxPPP> read(Long id) {
        return dao.read(id);
    }

    @Override
    public List<PasosxPPP> readAll() {
        return dao.readAll();
    }

    @Override
    public List<PasosxPPP> findByPracticasId(Long practicasId) {
        return dao.findByPracticasId(practicasId);
    }

    @Override
    public List<PasosxPPP> findByPasosId(Long pasosId) {
        return dao.findByPasosId(pasosId);
    }

    @Override
    public List<PasosxPPP> initializeForPracticas(Long practicasId) {
        Practicas practicas = practicasRepository.findById(practicasId)
                .orElseThrow(() -> new IllegalArgumentException("Practicas no encontrada: " + practicasId));

        // Pasos activos
        List<Pasos> activos = pasosRepository.findByEstado(Estado.ACTIVO);

        // Ya existentes para la práctica
        List<PasosxPPP> existentes = pasosxPPPRepository.findByPasosxPPPS_IdPracticas(practicasId);
        Set<Long> pasosIdsExistentes = existentes.stream()
                .map(px -> px.getPracticasPasosxPPP() != null ? px.getPracticasPasosxPPP().getIdPasos() : null)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        List<PasosxPPP> creados = new ArrayList<>();
        for (Pasos paso : activos) {
            if (!pasosIdsExistentes.contains(paso.getIdPasos())) {
                PasosxPPP nuevo = new PasosxPPP();
                nuevo.setPracticasPasosxPPP(paso);
                nuevo.setPasosxPPPS(practicas);
                nuevo.setEstado(Estado.INACTIVO); // estado inicial
                creados.add(pasosxPPPRepository.save(nuevo));
            }
        }
        return creados;
    }
}