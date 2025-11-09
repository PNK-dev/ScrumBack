package pe.edu.pe.mspracticas.repository;

import pe.edu.pe.mspracticas.domain.Empresa;
import pe.edu.pe.mspracticas.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    List<Empresa> findByEstado(Estado estado);
    Optional<Empresa> findByRuc(String ruc);
}