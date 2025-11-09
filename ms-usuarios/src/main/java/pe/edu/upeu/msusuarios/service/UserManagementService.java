package pe.edu.upeu.msusuarios.service;

import pe.edu.upeu.msusuarios.dto.UserCreateRequest;
import pe.edu.upeu.msusuarios.dto.UserResponse;

public interface UserManagementService {
    UserResponse createPersonaUsuario(UserCreateRequest request);
}
