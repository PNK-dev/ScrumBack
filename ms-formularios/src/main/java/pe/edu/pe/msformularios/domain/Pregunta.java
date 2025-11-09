package pe.edu.pe.msformularios.domain;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.pe.msformularios.domain.enums.TipoPregunta;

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

    // Almacena el tipo de pregunta como String ('ELECCION_MULTIPLE', 'TEXTO_ABIERTO', etc.)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPregunta tipoPregunta;

    // Relación: Muchas preguntas pertenecen a un solo Formulario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formulario_id", nullable = false)
    private Formulario formulario;

    // Relación: Una pregunta puede tener muchas Opciones (solo si aplica el tipo)
    // El cascade es clave: si eliminas la pregunta, se eliminan sus opciones.
    // El orphanRemoval asegura que si una opción se desvincula de la lista, se elimine de la DB.
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default // <--- SOLUCIÓN: Asegura que el builder inicialice esta lista
    private List<OpcionPregunta> opciones = new ArrayList<>();
}