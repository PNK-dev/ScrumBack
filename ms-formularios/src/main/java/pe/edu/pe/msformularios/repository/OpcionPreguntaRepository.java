package pe.edu.pe.msformularios.repository;

import pe.edu.pe.msformularios.domain.OpcionPregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OpcionPreguntaRepository extends JpaRepository<OpcionPregunta, Long> {
    // Por ejemplo:
    // List<OpcionPregunta> findByPreguntaId(Long preguntaId);
}