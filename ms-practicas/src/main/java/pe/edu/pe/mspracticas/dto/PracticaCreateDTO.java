package pe.edu.pe.mspracticas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class PracticaCreateDTO {

    @NotNull(message = "El id del estudiante es obligatorio")
    private Long idEstudiante;

    private String nombreEstudiante;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    private Set<Long> empresaId;

    private Set<Long> tutorId;


}
