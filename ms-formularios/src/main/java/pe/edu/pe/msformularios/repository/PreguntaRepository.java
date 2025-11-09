package pe.edu.pe.msformularios.repository;

import pe.edu.pe.msformularios.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    // Por ejemplo, podrías querer buscar todas las preguntas de un formulario específico:
    // List<Pregunta> findByFormularioId(Long formularioId);
}