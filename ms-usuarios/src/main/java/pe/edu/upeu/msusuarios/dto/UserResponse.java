package pe.edu.upeu.msusuarios.dto;

import java.util.List;

public class UserResponse {
    private Long idUsuario;
    private String username;
    private PersonaDTO persona;
    private List<String> roles;

    public UserResponse() {}

    public UserResponse(Long idUsuario, String username, PersonaDTO persona, List<String> roles) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.persona = persona;
        this.roles = roles;
    }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public PersonaDTO getPersona() { return persona; }
    public void setPersona(PersonaDTO persona) { this.persona = persona; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
