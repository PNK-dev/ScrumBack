package pe.edu.pe.msformularios.application.dto;

import pe.edu.pe.msformularios.domain.OpcionPregunta;

public record OpcionPreguntaResponseDTO(
        Long id,
        String textoOpcion
) {
    public static OpcionPreguntaResponseDTO fromEntity(OpcionPregunta entity) {
        return new OpcionPreguntaResponseDTO(entity.getId(), entity.getTextoOpcion());
    }
}