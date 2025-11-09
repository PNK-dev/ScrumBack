package pe.edu.pe.mspracticas.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pe.edu.pe.mspracticas.dao.PasosxPPPDao;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.repository.PasosxPPPRepository;

import java.util.List;
import java.util.Optional;

@Component
public class PasosxPPPDaoImpl implements PasosxPPPDao {

    @Autowired
    private PasosxPPPRepository repository;

    @Override
    public PasosxPPP create(PasosxPPP entity) {
        return repository.save(entity);
    }

    @Override
    public PasosxPPP update(PasosxPPP entity) {
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Optional<PasosxPPP> read(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<PasosxPPP> readAll() {
        return repository.findAll();
    }

    @Override
    public List<PasosxPPP> findByPracticasId(Long practicasId) {
        return repository.findByPasosxPPPS_IdPracticas(practicasId);
    }

    @Override
    public List<PasosxPPP> findByPasosId(Long pasosId) {
        return repository.findByPracticasPasosxPPP_IdPasos(pasosId);
    }
}