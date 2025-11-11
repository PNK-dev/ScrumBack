package pe.edu.pe.msformularios.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "formularios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Formulario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String descripcion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false, updatable = false)
    @Builder.Default // Asegura que se inicialice en el constructor @Builder
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Relación OneToMany: Eliminación en cascada y manejo de huérfanos
    @OneToMany(mappedBy = "formulario", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default // Asegura la inicialización de la lista de preguntas
    private List<Pregunta> preguntas = new ArrayList<>();
}