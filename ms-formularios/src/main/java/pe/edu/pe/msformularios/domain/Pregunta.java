package pe.edu.pe.msformularios.domain;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.pe.msformularios.domain.enums.TipoPregunta; // Asumiendo que el enum está en domain.enums
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "preguntas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String textoPregunta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPregunta tipoPregunta;

    // Relación ManyToOne: Muchas preguntas pertenecen a un formulario (Lazy loading)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formulario_id", nullable = false)
    private Formulario formulario;

    // Relación OneToMany: Eliminación en cascada y manejo de huérfanos para opciones
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default // Asegura la inicialización de la lista de opciones
    private List<OpcionPregunta> opciones = new ArrayList<>();
}