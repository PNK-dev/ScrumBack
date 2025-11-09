package pe.edu.upeu.msusuarios.service;

import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.dto.PersonaCreateDTO;

import java.util.Optional;

public interface UsuarioService {
    Optional<Usuario> findByUsername(String username);
    Usuario createUser(String username, String rawPassword, Long personaId, String... roles);

    /**
     * Update an existing user identified by username. Any null/blank fields are ignored.
     * If roles are provided, they replace current roles (ROLE_USER will always be ensured).
     * If personaPatch is provided, non-null fields will be merged; if user has no persona, a new one will be created.
     */
    Usuario updateUser(String username, String newRawPassword, PersonaCreateDTO personaPatch, String... roles);
}
