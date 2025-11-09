package pe.edu.pe.msformularios.application.dto;

import pe.edu.pe.msformularios.domain.Formulario;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record FormularioResponseDTO(
        Long id,
        String titulo,
        String descripcion,
        LocalDateTime fechaCreacion,
        List<PreguntaResponseDTO> preguntas
) {
    public static FormularioResponseDTO fromEntity(Formulario entity) {
        List<PreguntaResponseDTO> preguntasDTO = entity.getPreguntas().stream()
                .map(PreguntaResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return new FormularioResponseDTO(
                entity.getId(),
                entity.getTitulo(),
                entity.getDescripcion(),
                entity.getFechaCreacion(),
                preguntasDTO
        );
    }
}