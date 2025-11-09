package pe.edu.pe.mspracticas.dao;
import pe.edu.pe.mspracticas.domain.Empresa;
import pe.edu.pe.mspracticas.enums.Estado;

import java.util.List;
import java.util.Optional;

public interface EmpresaDao{
    Empresa create(Empresa empresa);
    Empresa update(Empresa empresa);
    void delete(Long id);
    Optional<Empresa> read(Long id);
    List<Empresa> readAll();

    List<Empresa> findByEstado(Estado estado);
}