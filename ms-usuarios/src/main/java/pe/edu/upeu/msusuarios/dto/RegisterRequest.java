package pe.edu.upeu.msusuarios.dto;

import java.util.List;

public class RegisterRequest {
    private String username;
    private String password;
    private Long personaId; // opcional
    private List<String> roles; // e.g., ["ADMIN", "TUTOR"] o ["ROLE_ADMIN"]

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Long getPersonaId() { return personaId; }
    public void setPersonaId(Long personaId) { this.personaId = personaId; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
