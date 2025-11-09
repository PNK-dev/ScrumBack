package pe.edu.upeu.msusuarios.roles.impl;

import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.domain.Tutor;
import pe.edu.upeu.msusuarios.repository.TutorRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;

@Component
public class TutorRoleLinker implements RoleEntityLinker {

    private final TutorRepository tutorRepository;

    public TutorRoleLinker(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    @Override
    public boolean supports(String roleName) {
        return "ROLE_TUTOR".equals(roleName);
    }

    @Override
    public void linkIfMissing(Persona persona) {
        tutorRepository.findByTutor_IdPersona(persona.getIdPersona())
            .orElseGet(() -> {
                Tutor t = new Tutor();
                t.setTutor(persona);
                return tutorRepository.save(t);
            });
    }
}
