package pe.edu.upeu.msusuarios.roles.impl;

import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Coordinador;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.repository.CoordinadorRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;

@Component
public class CoordinadorRoleLinker implements RoleEntityLinker {

    private final CoordinadorRepository coordinadorRepository;

    public CoordinadorRoleLinker(CoordinadorRepository coordinadorRepository) {
        this.coordinadorRepository = coordinadorRepository;
    }

    @Override
    public boolean supports(String roleName) {
        return "ROLE_COORDINADOR".equals(roleName);
    }

    @Override
    public void linkIfMissing(Persona persona) {
        coordinadorRepository.findByCoordinador_IdPersona(persona.getIdPersona())
            .orElseGet(() -> {
                Coordinador c = new Coordinador();
                c.setCoordinador(persona);
                return coordinadorRepository.save(c);
            });
    }
}
