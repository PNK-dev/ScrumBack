package pe.edu.upeu.msusuarios.dao.impl;

import org.springframework.stereotype.Repository;
import pe.edu.upeu.msusuarios.dao.UsuarioDao;
import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.repository.UsuarioRepository;

import java.util.Optional;

@Repository
public class UsuarioDaoImpl implements UsuarioDao {

    private final UsuarioRepository repository;

    public UsuarioDaoImpl(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    @Override
    public Usuario save(Usuario usuario) {
        return repository.save(usuario);
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }
}
