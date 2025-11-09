package pe.edu.upeu.msusuarios.dto;

import java.util.List;

public class UserCreateRequest {
    private PersonaCreateDTO persona;
    private String username;
    private String password;
    private List<String> roles;

    // Opcionales para estudiantes
    private String estudianteCodigo;
    private String estudianteCiclo;
    private String estudianteEstado;

    public PersonaCreateDTO getPersona() { return persona; }
    public void setPersona(PersonaCreateDTO persona) { this.persona = persona; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public String getEstudianteCodigo() { return estudianteCodigo; }
    public void setEstudianteCodigo(String estudianteCodigo) { this.estudianteCodigo = estudianteCodigo; }

    public String getEstudianteCiclo() { return estudianteCiclo; }
    public void setEstudianteCiclo(String estudianteCiclo) { this.estudianteCiclo = estudianteCiclo; }

    public String getEstudianteEstado() { return estudianteEstado; }
    public void setEstudianteEstado(String estudianteEstado) { this.estudianteEstado = estudianteEstado; }
}
