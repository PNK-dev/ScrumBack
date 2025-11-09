package pe.edu.pe.msformularios.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record FormularioRequestDTO(
        @NotBlank(message = "El título del formulario es obligatorio")
        String titulo,

        String descripcion,

        @NotNull(message = "El formulario debe contener al menos una pregunta")
        @NotEmpty(message = "La lista de preguntas no puede estar vacía")
        List<PreguntaRequestDTO> preguntas
) {}