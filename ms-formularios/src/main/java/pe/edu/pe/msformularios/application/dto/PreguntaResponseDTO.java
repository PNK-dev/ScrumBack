package pe.edu.pe.msformularios.application.dto;

import pe.edu.pe.msformularios.domain.Pregunta;
import pe.edu.pe.msformularios.domain.enums.TipoPregunta;
import java.util.List;
import java.util.stream.Collectors;

public record PreguntaResponseDTO(
        Long id,
        String textoPregunta,
        TipoPregunta tipoPregunta,
        List<OpcionPreguntaResponseDTO> opciones
) {
    public static PreguntaResponseDTO fromEntity(Pregunta entity) {
        List<OpcionPreguntaResponseDTO> opcionesDTO = entity.getOpciones().stream()
                .map(OpcionPreguntaResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return new PreguntaResponseDTO(
                entity.getId(),
                entity.getTextoPregunta(),
                entity.getTipoPregunta(),
                opcionesDTO
        );
    }
}