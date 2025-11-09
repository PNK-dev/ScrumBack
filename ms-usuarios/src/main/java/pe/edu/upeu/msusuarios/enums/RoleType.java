package pe.edu.upeu.msusuarios.enums;

public enum RoleType {
    ADMIN,
    SECRETARIA,
    TUTOR,
    DIRECTOR,
    ESTUDIANTE,
    COORDINADOR;

    public String asAuthority() {
        return this.name().startsWith("ROLE_") ? this.name() : "ROLE_" + this.name();
    }
}
