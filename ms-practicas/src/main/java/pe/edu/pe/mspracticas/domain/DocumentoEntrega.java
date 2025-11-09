package pe.edu.pe.mspracticas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "documento_entrega")
public class DocumentoEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocumentoEntrega;

    @ManyToOne
    @JoinColumn(name = "pasos_x_ppp_id", nullable = false)
    private PasosxPPP pasosxPPP;

    @Column(name = "tipo_documento", length = 100)
    private String tipoDocumento;

    @Column(name = "archivo_id", nullable = false, length = 255)
    private String archivoId;

    @Column(name = "filename", length = 500)
    private String filename;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    // Campos específicos para CARTA_PRESENTACION
    @Column(name = "numero_carta", length = 100)
    private String numeroCarta;

    @Column(name = "destinatario_empresa", length = 255)
    private String destinatarioEmpresa;

    @Column(name = "destinatario_nombre", length = 255)
    private String destinatarioNombre;

    @Column(name = "destinatario_cargo", length = 255)
    private String destinatarioCargo;

    @Column(name = "alumno_codigo", length = 50)
    private String alumnoCodigo;

    // Metadatos adicionales en JSON (para campos dinámicos como "carta" con todos los detalles)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json")
    private Map<String, Object> metadata;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
    }
}
