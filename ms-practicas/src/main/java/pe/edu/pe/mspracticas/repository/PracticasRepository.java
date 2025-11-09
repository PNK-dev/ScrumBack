package pe.edu.pe.mspracticas.repository;

import pe.edu.pe.mspracticas.domain.Practicas;
import pe.edu.pe.mspracticas.enums.EstadoPracticas;
import pe.edu.pe.mspracticas.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Collection;

@Repository
public interface PracticasRepository extends JpaRepository<Practicas, Long> {
    List<Practicas> findByEstado(EstadoPracticas estado);
    boolean existsByEstadoAndIdEstudiante(EstadoPracticas estado, Integer idEstudiante);
    boolean existsByCodigoEstudianteAndEstadoIn(String codigoEstudiante, Collection<EstadoPracticas> estados);
    boolean existsByCodigoEstudianteAndEstadoIsNull(String codigoEstudiante);
    List<Practicas> findByCodigoEstudianteOrderByFechaSolicitudDesc(String codigoEstudiante);

    @Query("select distinct p from Practicas p join p.empresas e where p.estado in (:estados)")
    List<Practicas> findConEmpresaYEstadoIn(Collection<EstadoPracticas> estados);

    @Query("select distinct p from Practicas p " +
           "join p.empresas e " +
           "join p.pasosxPPPS px " +
           "join px.practicasPasosxPPP paso " +
           "where upper(paso.nombrecorto) = upper(:nombrecorto) and px.estado = :estado")
    List<Practicas> findEmpresaValidadaPorPaso(@Param("estado") Estado estado,
                                               @Param("nombrecorto") String nombrecorto);

    @Query("select distinct p from Practicas p " +
           "join p.empresas e " +
           "join p.pasosxPPPS px " +
           "join px.practicasPasosxPPP paso " +
           "where upper(paso.nombrecorto) = upper(:nombrecorto) and (px.estado is null or px.estado <> :estado)")
    List<Practicas> findEmpresaNoValidadaPorPaso(@Param("estado") Estado estado,
                                                 @Param("nombrecorto") String nombrecorto);

    @Query("select count(e) from Practicas p join p.empresas e where p.idPracticas = :id")
    long countEmpresasByPracticaId(@Param("id") Long id);
}