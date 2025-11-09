package pe.edu.pe.mspracticas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.pe.mspracticas.domain.PracticaDocumento;
import pe.edu.pe.mspracticas.enums.DocumentoEstado;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;

public interface PracticaDocumentoRepository extends JpaRepository<PracticaDocumento, Long> {
    List<PracticaDocumento> findByPractica_IdPracticas(Long practicaId);
    List<PracticaDocumento> findByPractica_IdPracticasAndPaso_IdPasos(Long practicaId, Long pasoId);
    List<PracticaDocumento> findByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumento(Long practicaId, Long pasoId, DocumentoTipo tipo);
    long countByPractica_IdPracticasAndPaso_IdPasosAndTipoDocumentoAndEstado(Long practicaId, Long pasoId, DocumentoTipo tipo, DocumentoEstado estado);
}
