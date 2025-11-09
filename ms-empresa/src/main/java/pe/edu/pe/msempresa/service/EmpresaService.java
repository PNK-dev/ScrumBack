package pe.edu.pe.msempresa.service;

import pe.edu.pe.msempresa.domain.Empresa;

import java.util.List;
import java.util.Optional;

public interface EmpresaService {

    Empresa create(Empresa empresa);

    Empresa update(Empresa empresa);

    void delete(Long id);

    Optional<Empresa> read(Long id);

    List<Empresa> readAll();

    List<Empresa> readAllActivas();

    List<Empresa> searchByNombre(String nombre);

    List<Empresa> searchByNombreAndEstado(String nombre, String estado);

    Optional<Empresa> findByRuc(String ruc);

    void seleccionar(String ruc, String codigoEstudiante, String nombreEstudiante);
}