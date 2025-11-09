package pe.edu.upeu.msusuarios.roles.impl;

import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Estudiante;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.repository.EstudianteRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;

@Component
public class EstudianteRoleLinker implements RoleEntityLinker {

    private final EstudianteRepository estudianteRepository;

    public EstudianteRoleLinker(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    @Override
    public boolean supports(String roleName) {
        return "ROLE_ESTUDIANTE".equals(roleName);
    }

    @Override
    public void linkIfMissing(Persona persona) {
        estudianteRepository.findByPersona_IdPersona(persona.getIdPersona())
            .orElseGet(() -> {
                Estudiante e = new Estudiante();
                e.setPersona(persona);
                return estudianteRepository.save(e);
            });
    }
}
