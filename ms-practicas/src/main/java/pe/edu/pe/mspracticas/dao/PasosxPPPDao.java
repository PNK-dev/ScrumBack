package pe.edu.pe.mspracticas.dao;

import pe.edu.pe.mspracticas.domain.PasosxPPP;

import java.util.List;
import java.util.Optional;

public interface PasosxPPPDao {
    PasosxPPP create(PasosxPPP entity);
    PasosxPPP update(PasosxPPP entity);
    void delete(Long id);
    Optional<PasosxPPP> read(Long id);
    List<PasosxPPP> readAll();

    List<PasosxPPP> findByPracticasId(Long practicasId);
    List<PasosxPPP> findByPasosId(Long pasosId);
}