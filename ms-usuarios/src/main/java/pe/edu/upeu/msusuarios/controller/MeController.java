package pe.edu.upeu.msusuarios.controller;

import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import pe.edu.upeu.msusuarios.domain.Estudiante;
import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.repository.EstudianteRepository;
import pe.edu.upeu.msusuarios.repository.UsuarioRepository;

import java.text.ParseException;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class MeController {

    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    public MeController(EstudianteRepository estudianteRepository, UsuarioRepository usuarioRepository) {
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
    }


    @GetMapping("/me")
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ESTUDIANTE','USER','ESTUDIANTE' )")
    public ResponseEntity<?> me(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing Bearer token");
            }
            String token = authorization.substring(7);
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();

            String codigo = claims.getStringClaim("codigo");
            Optional<Estudiante> est;
            if (codigo != null && !codigo.isBlank()) {
                est = estudianteRepository.findByCodigo(codigo);
            } else {
                String username = claims.getSubject();
                if (username == null || username.isBlank()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Token missing 'codigo' claim and 'sub' subject");
                }
                Optional<Usuario> maybeUser = usuarioRepository.findByUsername(username);
                if (maybeUser.isEmpty() || maybeUser.get().getPersona() == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario or Persona not found for subject");
                }
                Long personaId = maybeUser.get().getPersona().getIdPersona();
                est = estudianteRepository.findByPersona_IdPersona(personaId);
            }
            return est.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Estudiante not found"));
        } catch (ParseException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid token");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
