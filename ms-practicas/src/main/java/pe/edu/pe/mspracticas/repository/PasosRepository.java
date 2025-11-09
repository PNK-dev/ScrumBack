package pe.edu.pe.mspracticas.repository;

import pe.edu.pe.mspracticas.domain.Pasos;
import pe.edu.pe.mspracticas.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PasosRepository extends JpaRepository<Pasos, Long> {
    List<Pasos> findByEstado(Estado estado);
}