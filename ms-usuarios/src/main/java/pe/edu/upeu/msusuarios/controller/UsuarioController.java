package pe.edu.upeu.msusuarios.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.upeu.msusuarios.dto.UserCreateRequest;
import pe.edu.upeu.msusuarios.dto.UserResponse;
import pe.edu.upeu.msusuarios.service.UserManagementService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UserManagementService userManagementService;

    public UsuarioController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUsuario(@RequestBody UserCreateRequest request) {
        UserResponse response = userManagementService.createPersonaUsuario(request);
        return ResponseEntity.ok(response);
    }
}
