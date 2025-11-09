package pe.edu.pe.mspracticas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.pe.mspracticas.domain.PasoDocumento;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;

public interface PasoDocumentoRepository extends JpaRepository<PasoDocumento, Long> {
    List<PasoDocumento> findByPaso_IdPasos(Long pasoId);
    Optional<PasoDocumento> findByPaso_IdPasosAndTipoDocumento(Long pasoId, DocumentoTipo tipoDocumento);
}
