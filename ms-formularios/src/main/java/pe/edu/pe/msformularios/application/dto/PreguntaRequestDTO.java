package pe.edu.pe.msformularios.application.dto;

import pe.edu.pe.msformularios.domain.enums.TipoPregunta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PreguntaRequestDTO(
        Long id,
        @NotBlank(message = "El texto de la pregunta no puede estar vacío")
        String textoPregunta,

        @NotNull(message = "El tipo de pregunta es obligatorio")
        TipoPregunta tipoPregunta,

        // Lista de opciones para preguntas de ELECCION_MULTIPLE o VERDADERO_FALSO.
        // Es opcional (puede ser null) para preguntas de TEXTO_ABIERTO.
        List<String> opciones
) {}