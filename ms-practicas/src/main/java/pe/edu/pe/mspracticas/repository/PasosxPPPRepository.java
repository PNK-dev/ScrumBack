package pe.edu.pe.mspracticas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.pe.mspracticas.domain.PasosxPPP;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasosxPPPRepository extends JpaRepository<PasosxPPP, Long> {

    List<PasosxPPP> findByPasosxPPPS_IdPracticas(Long practicasId);

    List<PasosxPPP> findByPracticasPasosxPPP_IdPasos(Long pasosId);

    Optional<PasosxPPP> findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_NombrecortoIgnoreCase(Long practicasId, String nombrecorto);

    Optional<PasosxPPP> findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_IdPasos(Long practicasId, Long pasoId);
}