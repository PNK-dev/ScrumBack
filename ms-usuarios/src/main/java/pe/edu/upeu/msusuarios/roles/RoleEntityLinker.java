package pe.edu.upeu.msusuarios.roles;

import pe.edu.upeu.msusuarios.domain.Persona;

public interface RoleEntityLinker {
    boolean supports(String roleName); //Aca va ROLE_ESTUDIANTE
    void linkIfMissing(Persona persona);
}
