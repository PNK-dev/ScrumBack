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
    @Builder.Default // <--- SOLUCIÓN
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToMany(mappedBy = "formulario", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default // <--- SOLUCIÓN
    private List<Pregunta> preguntas = new ArrayList<>();

}