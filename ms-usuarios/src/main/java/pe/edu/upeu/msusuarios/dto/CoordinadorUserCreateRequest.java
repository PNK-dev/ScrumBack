package pe.edu.upeu.msusuarios.dto;

import java.util.List;

public class CoordinadorUserCreateRequest {
    private PersonaCreateDTO persona;
    private String username;
    private String password;
    private List<String> roles; // opcional, si es null se usará ["COORDINADOR"]

    // Campos propios de Coordinador
    private String codigo;
    private String estado;

    public PersonaCreateDTO getPersona() { return persona; }
    public void setPersona(PersonaCreateDTO persona) { this.persona = persona; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
