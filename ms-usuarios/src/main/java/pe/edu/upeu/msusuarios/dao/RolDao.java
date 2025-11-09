package pe.edu.upeu.msusuarios.dao;

import pe.edu.upeu.msusuarios.domain.Rol;

import java.util.Optional;

public interface RolDao {
    Optional<Rol> findByNombre(String nombre);
    Rol save(Rol rol);
}
