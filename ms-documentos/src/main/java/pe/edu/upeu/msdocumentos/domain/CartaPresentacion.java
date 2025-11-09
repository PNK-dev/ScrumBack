package pe.edu.upeu.msdocumentos.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "cartas_presentacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartaPresentacion {
    @Id
    private String id;

    // Referencia externa (ms-practicas)
    private Long practicaId;

    // Identidad institucional
    private String uniNombre;           // UNIVERSIDAD PERUANA UNIÃ“N
    private String facultad;            // ESCUELA / FACULTAD
    private String programa;            // Programa/Unidad adicional
    private String eslogan;             // Eslogan del aÃ±o

    // Encabezado de carta
    private String numeroCarta;         // Ej: 0022-2025/UPeU-FIA-...
    private String lugarFecha;          // Ej: Lima, Ã‘aÃ±a, 22 de septiembre del 2025

    // Destinatario
    private String destinatarioNombre;  // Ej: Ing. EMILIANO DIAZ MORI
    private String destinatarioCargo;   // Ej: GERENTE GENERAL
    private String destinatarioEmpresa; // Ej: DUGITAL DESIGN GROUP S.A.C.

    // Cuerpo
    private String alumnoNombre;        // Ej: Joe Miguel Vilca Bayona
    private String alumnoCodigo;        // Ej: 202310697
    private String alumnoCiclo;         // Ej: VI
    private String escuelaProfesional;  // Ej: IngenierÃ­a de Sistemas
    private String universidad;         // Ej: Universidad Peruana UniÃ³n
    private String areaPracticas;       // Ej: FÃ¡brica de Software

    // Firma y pie de pÃ¡gina
    private String firmanteNombre;      // Ej: Ing. Roger ...
    private String firmanteCargo;       // Ej: DIRECTOR DE EP ...
    private String firmanteUnidad;      // Ej: FACULTAD DE ...
    private String firmaImagen;         // Ruta estÃ¡tica opcional: /img/firma-director.png
    private String piePagina;           // Texto de pie de pÃ¡gina

    private LocalDateTime createdAt;
}

