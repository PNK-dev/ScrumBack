package pe.edu.upeu.msusuarios.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.upeu.msusuarios.dto.UserCreateRequest;
import pe.edu.upeu.msusuarios.dto.UserResponse;
import pe.edu.upeu.msusuarios.service.UserManagementService;
import pe.edu.upeu.msusuarios.service.UsuarioService;
import pe.edu.upeu.msusuarios.dto.PersonaCreateDTO;
import pe.edu.upeu.msusuarios.repository.UsuarioRepository;
import pe.edu.upeu.msusuarios.domain.Usuario;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.upeu.msusuarios.dto.PersonaDTO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/user")
public class UserRegistrationController {

    private final UserManagementService userManagementService;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UserRegistrationController(UserManagementService userManagementService, UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.userManagementService = userManagementService;
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @org.springframework.web.bind.annotation.GetMapping
    public ResponseEntity<List<UserResponse>> list() {
        try {
            List<Usuario> usuarios = usuarioRepository.findAll();
            if (usuarios == null || usuarios.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            List<UserResponse> out = usuarios.stream().map(u -> {
                PersonaDTO p = null;
                if (u.getPersona() != null) {
                    p = new PersonaDTO();
                    p.setIdPersona(u.getPersona().getIdPersona());
                    p.setNombre(u.getPersona().getNombre());
                    p.setApellido(u.getPersona().getApellido());
                    p.setDni(u.getPersona().getDni());
                    p.setEdad(u.getPersona().getEdad());
                    p.setDireccion(u.getPersona().getDireccion());
                    p.setTelefono(u.getPersona().getTelefono());
                    p.setCorreo(u.getPersona().getCorreo());
                    p.setFechaNacimiento(u.getPersona().getFechaNacimiento());
                    p.setGenero(u.getPersona().getGenero());
                    p.setEstado(u.getPersona().getEstado());
                }
                List<String> roles = u.getRoles() != null ? u.getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList()) : java.util.Collections.emptyList();
                return new UserResponse(u.getId(), u.getUsername(), p, roles);
            }).collect(Collectors.toList());
            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody UserCreateRequest request) {
        try {
            // Asignar ROLE_USER por defecto si no se envían roles o vienen vacíos
            if (request.getRoles() == null || request.getRoles().isEmpty()) {
                request.setRoles(Collections.singletonList("ROLE_USER"));
            }
            UserResponse created = userManagementService.createPersonaUsuario(request);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/update")
    @Deprecated // mantener compatibilidad si se usó antes; preferir PUT
    public ResponseEntity<Void> updateDeprecated() { return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build(); }

    @org.springframework.web.bind.annotation.PutMapping("/register")
    public ResponseEntity<UserResponse> update(@RequestBody UserCreateRequest request) {
        try {
            if (request.getUsername() == null || request.getUsername().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            PersonaCreateDTO persona = request.getPersona();
            String newPassword = request.getPassword();
            java.util.List<String> roles = request.getRoles();
            String[] rolesArray = roles != null ? roles.toArray(new String[0]) : new String[0];

            var updated = usuarioService.updateUser(request.getUsername(), newPassword, persona, rolesArray);

            java.util.List<String> roleNames = updated.getRoles().stream().map(r -> r.getNombre()).toList();
            PersonaDTO p = null;
            if (updated.getPersona() != null) {
                p = new PersonaDTO();
                p.setIdPersona(updated.getPersona().getIdPersona());
                p.setNombre(updated.getPersona().getNombre());
                p.setApellido(updated.getPersona().getApellido());
                p.setDni(updated.getPersona().getDni());
                p.setEdad(updated.getPersona().getEdad());
                p.setDireccion(updated.getPersona().getDireccion());
                p.setTelefono(updated.getPersona().getTelefono());
                p.setCorreo(updated.getPersona().getCorreo());
                p.setFechaNacimiento(updated.getPersona().getFechaNacimiento());
                p.setGenero(updated.getPersona().getGenero());
                p.setEstado(updated.getPersona().getEstado());
            }
            UserResponse response = new UserResponse(updated.getId(), updated.getUsername(), p, roleNames);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // usuario no existe o rol desconocido
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateById(@PathVariable("id") Long id, @RequestBody UserCreateRequest request) {
        try {
            Usuario existing = usuarioRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            String username = existing.getUsername();

            PersonaCreateDTO persona = request.getPersona();
            String newPassword = request.getPassword();
            java.util.List<String> roles = request.getRoles();
            String[] rolesArray = roles != null ? roles.toArray(new String[0]) : new String[0];

            var updated = usuarioService.updateUser(username, newPassword, persona, rolesArray);

            java.util.List<String> roleNames = updated.getRoles().stream().map(r -> r.getNombre()).toList();
            PersonaDTO p = null;
            if (updated.getPersona() != null) {
                p = new PersonaDTO();
                p.setIdPersona(updated.getPersona().getIdPersona());
                p.setNombre(updated.getPersona().getNombre());
                p.setApellido(updated.getPersona().getApellido());
                p.setDni(updated.getPersona().getDni());
                p.setEdad(updated.getPersona().getEdad());
                p.setDireccion(updated.getPersona().getDireccion());
                p.setTelefono(updated.getPersona().getTelefono());
                p.setCorreo(updated.getPersona().getCorreo());
                p.setFechaNacimiento(updated.getPersona().getFechaNacimiento());
                p.setGenero(updated.getPersona().getGenero());
                p.setEstado(updated.getPersona().getEstado());
            }
            UserResponse response = new UserResponse(updated.getId(), updated.getUsername(), p, roleNames);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
