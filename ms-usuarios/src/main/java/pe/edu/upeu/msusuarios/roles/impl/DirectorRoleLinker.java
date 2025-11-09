package pe.edu.upeu.msusuarios.roles.impl;

import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Director;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.repository.DirectorRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;

@Component
public class DirectorRoleLinker implements RoleEntityLinker {

    private final DirectorRepository directorRepository;

    public DirectorRoleLinker(DirectorRepository directorRepository) {
        this.directorRepository = directorRepository;
    }

    @Override
    public boolean supports(String roleName) {
        return "ROLE_DIRECTOR".equals(roleName);
    }

    @Override
    public void linkIfMissing(Persona persona) {
        directorRepository.findByDirector_IdPersona(persona.getIdPersona())
            .orElseGet(() -> {
                Director d = new Director();
                d.setDirector(persona);
                return directorRepository.save(d);
            });
    }
}
