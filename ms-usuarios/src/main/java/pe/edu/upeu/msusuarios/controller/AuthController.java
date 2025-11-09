package pe.edu.upeu.msusuarios.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.msusuarios.dto.LoginRequest;
import pe.edu.upeu.msusuarios.dto.LoginResponse;
import pe.edu.upeu.msusuarios.dto.RegisterRequest;
import pe.edu.upeu.msusuarios.service.JwtService;
import pe.edu.upeu.msusuarios.service.UsuarioService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;
    private final long accessTtlSeconds;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UsuarioService usuarioService,
                          @Value("${security.jwt.access-ttl-seconds:3600}") long accessTtlSeconds) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
        this.accessTtlSeconds = accessTtlSeconds;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtService.generateToken(authentication, accessTtlSeconds);
        return ResponseEntity.ok(new LoginResponse(token, accessTtlSeconds));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        String[] roles = request.getRoles() != null ? request.getRoles().toArray(new String[0]) : new String[0];
        usuarioService.createUser(request.getUsername(), request.getPassword(), request.getPersonaId(), roles);
        return ResponseEntity.ok().build();
    }
}
