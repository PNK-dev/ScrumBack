package pe.edu.pe.mspracticas.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Convert;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.enums.EstadoConverter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Table(name = "Pasos")
public class Pasos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPasos;
    @Column(name = "nombre")
    private String nombre;

    @Column(name = "nombrecorto")
    private String nombrecorto;

    @Convert(converter = EstadoConverter.class)
    @Column(name = "estado")
    private Estado estado;

    @Column(name = "documentos")
    private Boolean documentos;

    @OneToMany(mappedBy = "practicasPasosxPPP", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<PasosxPPP> pasosxPPPS = new HashSet<>();
}