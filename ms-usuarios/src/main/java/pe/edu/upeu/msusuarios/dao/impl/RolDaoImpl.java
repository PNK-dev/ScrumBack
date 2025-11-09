package pe.edu.upeu.msusuarios.dao.impl;

import org.springframework.stereotype.Repository;
import pe.edu.upeu.msusuarios.dao.RolDao;
import pe.edu.upeu.msusuarios.domain.Rol;
import pe.edu.upeu.msusuarios.repository.RolRepository;

import java.util.Optional;

@Repository
public class RolDaoImpl implements RolDao {

    private final RolRepository repository;

    public RolDaoImpl(RolRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Rol> findByNombre(String nombre) {
        return repository.findByNombre(nombre);
    }

    @Override
    public Rol save(Rol rol) {
        return repository.save(rol);
    }
}
