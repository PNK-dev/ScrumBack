package pe.edu.pe.mspracticas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.pe.mspracticas.domain.DocumentoEntrega;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoEntregaRepository extends JpaRepository<DocumentoEntrega, Long> {

    List<DocumentoEntrega> findByPasosxPPP_IdPassosXPPP(Long pasosxPPPId);

    Optional<DocumentoEntrega> findFirstByPasosxPPP_IdPassosXPPPOrderByFechaRegistroDesc(Long pasosxPPPId);

    Optional<DocumentoEntrega> findByArchivoId(String archivoId);

    List<DocumentoEntrega> findByTipoDocumento(String tipoDocumento);
}
