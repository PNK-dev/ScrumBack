package pe.edu.pe.mspracticas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Convert;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.enums.EstadoConverter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "PasosxPPP")
public class PasosxPPP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPassosXPPP;

    @ManyToOne
    @JoinColumn(name = "pasos_id")
    private Pasos practicasPasosxPPP;


    @ManyToOne
    @JoinColumn(name = "practicas_id")
    private Practicas pasosxPPPS;

    @Convert(converter = EstadoConverter.class)
    @Column(name = "estado")
    private Estado estado;

    @Column(name = "pdf_id")
    private String pdfId;


}
