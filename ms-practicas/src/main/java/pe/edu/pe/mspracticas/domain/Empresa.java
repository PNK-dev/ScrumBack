package  pe.edu.pe.mspracticas.domain;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Convert;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.enums.EstadoConverter;

@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Table(name = "Empresa")
public class Empresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmpresa;
    @Column(name = "ruc")
    private String ruc;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "representante")
    private String representante;

    @Convert(converter = EstadoConverter.class)
    @Column(name = "estado")
    private Estado estado;

    @Column(name = "email")
    private String email;


    @ManyToMany(mappedBy = "empresas")
    @JsonIgnore
    private Set<Practicas> practicas = new HashSet<>();
}