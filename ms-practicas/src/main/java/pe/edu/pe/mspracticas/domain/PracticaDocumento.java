package pe.edu.pe.mspracticas.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.pe.mspracticas.enums.DocumentoTipo;
import pe.edu.pe.mspracticas.enums.DocumentoEstado;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "PracticaDocumento")
public class PracticaDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPracticaDocumento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "practica_id")
    private Practicas practica;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paso_id")
    private Pasos paso;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 40)
    private DocumentoTipo tipoDocumento;

    // Referencia al archivo en ms-documentos (GridFS)
    @Column(name = "archivo_id", nullable = false, length = 64)
    private String archivoId;

    @Column(name = "filename")
    private String filename;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida;

    @Column(name = "fecha_valida_hasta")
    private LocalDate fechaValidaHasta;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private DocumentoEstado estado = DocumentoEstado.ENTREGADO;

    @Column(name = "observacion", length = 500)
    private String observacion;
}
