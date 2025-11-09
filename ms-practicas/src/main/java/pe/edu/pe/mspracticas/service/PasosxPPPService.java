package pe.edu.pe.mspracticas.service;

import pe.edu.pe.mspracticas.domain.PasosxPPP;

import java.util.List;
import java.util.Optional;

public interface PasosxPPPService {
    PasosxPPP create(PasosxPPP entity);
    PasosxPPP update(PasosxPPP entity);
    void delete(Long id);
    Optional<PasosxPPP> read(Long id);
    List<PasosxPPP> readAll();

    List<PasosxPPP> findByPracticasId(Long practicasId);
    List<PasosxPPP> findByPasosId(Long pasosId);

    /**
     * Initialize PasosxPPP for a given Practicas by inserting all active Pasos
     * that are not yet associated. Returns the list of created associations.
     */
    List<PasosxPPP> initializeForPracticas(Long practicasId);
}