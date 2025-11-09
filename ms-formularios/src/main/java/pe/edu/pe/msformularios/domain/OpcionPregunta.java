package pe.edu.pe.msformularios.domain;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "opciones_pregunta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpcionPregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String textoOpcion;

    // Relación: Muchas opciones pertenecen a una sola Pregunta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pregunta_id", nullable = false)
    private Pregunta pregunta;
}