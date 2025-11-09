package pe.edu.upeu.msusuarios.dao;

import pe.edu.upeu.msusuarios.domain.Usuario;

import java.util.Optional;

public interface UsuarioDao {
    Optional<Usuario> findByUsername(String username);
    Usuario save(Usuario usuario);
    boolean existsByUsername(String username);
}
