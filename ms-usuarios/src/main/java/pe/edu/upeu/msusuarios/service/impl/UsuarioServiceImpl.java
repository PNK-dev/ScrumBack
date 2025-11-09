package pe.edu.upeu.msusuarios.service.impl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upeu.msusuarios.dao.RolDao;
import pe.edu.upeu.msusuarios.dao.UsuarioDao;
import pe.edu.upeu.msusuarios.domain.Persona;
import pe.edu.upeu.msusuarios.domain.Rol;
import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.repository.PersonaRepository;
import pe.edu.upeu.msusuarios.roles.RoleEntityLinker;
import pe.edu.upeu.msusuarios.service.UsuarioService;
import pe.edu.upeu.msusuarios.enums.RoleType;
import pe.edu.upeu.msusuarios.dto.PersonaCreateDTO;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDao usuarioDao;
    private final RolDao rolDao;
    private final PersonaRepository personaRepository;
    private final PasswordEncoder passwordEncoder;
    private final List<RoleEntityLinker> roleEntityLinkers;

    public UsuarioServiceImpl(UsuarioDao usuarioDao, RolDao rolDao, PersonaRepository personaRepository, PasswordEncoder passwordEncoder,
                              List<RoleEntityLinker> roleEntityLinkers) {
        this.usuarioDao = usuarioDao;
        this.rolDao = rolDao;
        this.personaRepository = personaRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleEntityLinkers = roleEntityLinkers;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return usuarioDao.findByUsername(username);
    }

    @Override
    @Transactional
    public Usuario createUser(String username, String rawPassword, Long personaId, String... roles) {
        if (usuarioDao.existsByUsername(username)) {
            throw new IllegalArgumentException("Username ya existe: " + username);
        }

        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setEnabled(true);

        Persona persona = null;
        if (personaId != null) {
            persona = personaRepository.findById(personaId)
                    .orElseThrow(() -> new IllegalArgumentException("Persona no encontrada: " + personaId));
            u.setPersona(persona);
        }

        Set<Rol> rolSet = new HashSet<>();
        if (roles != null) {
            for (String r : roles) {
                if (r == null || r.trim().isEmpty()) {
                    continue;
                }
                String raw = r.trim();
                if (raw.startsWith("ROLE_")) {
                    raw = raw.substring(5);
                }
                RoleType roleType;
                try {
                    roleType = RoleType.valueOf(raw.toUpperCase());
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Rol desconocido: " + r);
                }
                String nombreRol = "ROLE_" + roleType.name();
                Rol rol = rolDao.findByNombre(nombreRol)
                        .orElseGet(() -> {
                            Rol nuevo = new Rol();
                            nuevo.setNombre(nombreRol);
                            return rolDao.save(nuevo);
                        });
                rolSet.add(rol);
            }
        }

        // Siempre añadir ROLE_USER por defecto
        Rol baseUserRole = rolDao.findByNombre("ROLE_USER")
                .orElseGet(() -> {
                    Rol nuevo = new Rol();
                    nuevo.setNombre("ROLE_USER");
                    return rolDao.save(nuevo);
                });
        rolSet.add(baseUserRole);

        // Guardar usuario
        u.setRoles(rolSet);
        Usuario saved = usuarioDao.save(u);

        // Enlazar entidades por rol si hay persona
        if (persona != null && !rolSet.isEmpty()) {
            for (Rol rol : rolSet) {
                String roleName = rol.getNombre();
                for (RoleEntityLinker linker : roleEntityLinkers) {
                    if (linker.supports(roleName)) {
                        linker.linkIfMissing(persona);
                        break;
                    }
                }
            }
        }

        return saved;
    }

    @Override
    @Transactional
    public Usuario updateUser(String username, String newRawPassword, PersonaCreateDTO personaPatch, String... roles) {
        Usuario u = usuarioDao.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe: " + username));

        // Actualizar password si viene
        if (newRawPassword != null && !newRawPassword.isBlank()) {
            u.setPassword(passwordEncoder.encode(newRawPassword));
        }

        // Merge de persona
        Persona persona = u.getPersona();
        if (personaPatch != null) {
            if (persona == null) {
                persona = new Persona();
            }
            if (personaPatch.nombre != null) persona.setNombre(personaPatch.nombre);
            if (personaPatch.apellido != null) persona.setApellido(personaPatch.apellido);
            if (personaPatch.dni != null) persona.setDni(personaPatch.dni);
            if (personaPatch.edad != null) persona.setEdad(personaPatch.edad);
            if (personaPatch.direccion != null) persona.setDireccion(personaPatch.direccion);
            if (personaPatch.telefono != null) persona.setTelefono(personaPatch.telefono);
            if (personaPatch.correo != null) persona.setCorreo(personaPatch.correo);
            if (personaPatch.fechaNacimiento != null) persona.setFechaNacimiento(personaPatch.fechaNacimiento);
            if (personaPatch.genero != null) persona.setGenero(personaPatch.genero);
            if (personaPatch.estado != null) persona.setEstado(personaPatch.estado);
            persona = personaRepository.save(persona);
            u.setPersona(persona);
        }

        // Reemplazar roles si provistos
        if (roles != null && roles.length > 0) {
            Set<Rol> nuevoSet = new HashSet<>();
            for (String r : roles) {
                if (r == null || r.trim().isEmpty()) continue;
                String raw = r.trim();
                if (raw.startsWith("ROLE_")) raw = raw.substring(5);
                RoleType roleType;
                try {
                    roleType = RoleType.valueOf(raw.toUpperCase());
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Rol desconocido: " + r);
                }
                String nombreRol = "ROLE_" + roleType.name();
                Rol rol = rolDao.findByNombre(nombreRol)
                        .orElseGet(() -> {
                            Rol nuevo = new Rol();
                            nuevo.setNombre(nombreRol);
                            return rolDao.save(nuevo);
                        });
                nuevoSet.add(rol);
            }
            // asegurar ROLE_USER siempre
            Rol baseUserRole = rolDao.findByNombre("ROLE_USER")
                    .orElseGet(() -> {
                        Rol nuevo = new Rol();
                        nuevo.setNombre("ROLE_USER");
                        return rolDao.save(nuevo);
                    });
            nuevoSet.add(baseUserRole);
            u.setRoles(nuevoSet);
        }

        Usuario saved = usuarioDao.save(u);
        return saved;
    }
}

