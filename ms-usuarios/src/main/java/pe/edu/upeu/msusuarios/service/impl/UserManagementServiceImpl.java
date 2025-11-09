package pe.edu.upeu.msusuarios.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.dto.PersonaCreateDTO;
import pe.edu.upeu.msusuarios.dto.UserCreateRequest;
import pe.edu.upeu.msusuarios.dto.UserResponse;
import pe.edu.upeu.msusuarios.repository.PersonaRepository;
import pe.edu.upeu.msusuarios.service.UserManagementService;
import pe.edu.upeu.msusuarios.service.UsuarioService;
import pe.edu.upeu.msusuarios.service.EstudianteService;
import pe.edu.upeu.msusuarios.domain.Estudiante;
import pe.edu.upeu.msusuarios.dto.PersonaDTO;

@Service
public class UserManagementServiceImpl implements UserManagementService {

    private final PersonaRepository personaRepository;
    private final UsuarioService usuarioService;
    private final EstudianteService estudianteService;

    public UserManagementServiceImpl(PersonaRepository personaRepository, UsuarioService usuarioService, EstudianteService estudianteService) {
        this.personaRepository = personaRepository;
        this.usuarioService = usuarioService;
        this.estudianteService = estudianteService;
    }

    @Override
    @Transactional
    public UserResponse createPersonaUsuario(UserCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request vacío");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("username es requerido");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("password es requerido");
        }

        Persona persona = null;
        PersonaCreateDTO p = request.getPersona();
        if (p != null) {
            // Reusar por DNI si existe
            if (p.dni != null && !p.dni.isBlank()) {
                persona = personaRepository.findByDni(p.dni).orElse(null);
            }
            if (persona == null) {
                persona = new Persona();
                persona.setNombre(p.nombre);
                persona.setApellido(p.apellido);
                persona.setDni(p.dni);
                persona.setEdad(p.edad);
                persona.setDireccion(p.direccion);
                persona.setTelefono(p.telefono);
                persona.setCorreo(p.correo);
                persona.setFechaNacimiento(p.fechaNacimiento);
                persona.setGenero(p.genero);
                persona.setEstado(p.estado);
                persona = personaRepository.save(persona);
            }
        }

        Long personaId = persona != null ? persona.getIdPersona() : null;
        List<String> roles = request.getRoles();
        Usuario u = usuarioService.createUser(request.getUsername(), request.getPassword(), personaId,
                roles != null ? roles.toArray(new String[0]) : new String[0]);

        // Si incluye rol ESTUDIANTE y viene codigo, crear Estudiante enlazado a Persona
        boolean incluyeEstudiante = roles != null && roles.stream().anyMatch(r -> {
            String raw = r != null ? r.trim() : "";
            if (raw.startsWith("ROLE_")) raw = raw.substring(5);
            return "ESTUDIANTE".equalsIgnoreCase(raw);
        });
        if (incluyeEstudiante && persona != null && request.getEstudianteCodigo() != null && !request.getEstudianteCodigo().isBlank()) {
            Estudiante est = new Estudiante();
            est.setCodigo(request.getEstudianteCodigo());
            est.setEstado(request.getEstudianteEstado() != null ? request.getEstudianteEstado() : "ACTIVO");
            est.setCiclo(request.getEstudianteCiclo());
            est.setPersona(persona);
            estudianteService.create(est);
        }

        List<String> roleNames = u.getRoles().stream().map(Rol -> Rol.getNombre()).collect(Collectors.toList());
        PersonaDTO pDto = null;
        if (persona != null) {
            pDto = new PersonaDTO();
            pDto.setIdPersona(persona.getIdPersona());
            pDto.setNombre(persona.getNombre());
            pDto.setApellido(persona.getApellido());
            pDto.setDni(persona.getDni());
            pDto.setEdad(persona.getEdad());
            pDto.setDireccion(persona.getDireccion());
            pDto.setTelefono(persona.getTelefono());
            pDto.setCorreo(persona.getCorreo());
            pDto.setFechaNacimiento(persona.getFechaNacimiento());
            pDto.setGenero(persona.getGenero());
            pDto.setEstado(persona.getEstado());
        }
        return new UserResponse(u.getId(), u.getUsername(), pDto, roleNames);
    }
}
