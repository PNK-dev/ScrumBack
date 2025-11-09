package pe.edu.upeu.msusuarios.roles.impl;

import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.domain.Secretaria;
import pe.edu.upeu.msusuarios.repository.SecretariaRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;

@Component
public class SecretariaRoleLinker implements RoleEntityLinker {

    private final SecretariaRepository secretariaRepository;

    public SecretariaRoleLinker(SecretariaRepository secretariaRepository) {
        this.secretariaRepository = secretariaRepository;
    }

    @Override
    public boolean supports(String roleName) {
        return "ROLE_SECRETARIA".equals(roleName);
    }

    @Override
    public void linkIfMissing(Persona persona) {
        secretariaRepository.findBySecretaria_IdPersona(persona.getIdPersona())
            .orElseGet(() -> {
                Secretaria s = new Secretaria();
                s.setSecretaria(persona);
                return secretariaRepository.save(s);
            });
    }
}
