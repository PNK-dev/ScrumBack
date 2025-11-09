package pe.edu.pe.mspracticas.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "PasoDocumento")
public class PasoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPasoDocumento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paso_id")
    private Pasos paso; // Requisito pertenece a un Paso

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 40)
    private DocumentoTipo tipoDocumento;

    @Column(name = "minimo", nullable = false)
    private int minimo = 1;

    @Column(name = "maximo")
    private Integer maximo; // opcional (null = sin tope)

    // Fecha límite absoluta (prima sobre relativas si no es null)
    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    // Reglas relativas a fechas de la práctica
    @Column(name = "dias_despues_inicio")
    private Integer diasDespuesInicio;

    @Column(name = "dias_antes_fin")
    private Integer diasAntesFin;

    @Column(name = "obligatorio", nullable = false)
    private boolean obligatorio = true;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    // Permitir reabrir entregas fuera de plazo de forma manual
    @Column(name = "permitir_reapertura", nullable = false)
    private boolean permitirReapertura = true;
}
