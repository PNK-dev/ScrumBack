package pe.edu.upeu.msusuarios.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.upeu.msusuarios.domain.Usuario;
import pe.edu.upeu.msusuarios.service.UsuarioService;

import java.util.Optional;

@Component
@Order(0)
public class StartupAdminSeeder implements CommandLineRunner {

    private final UsuarioService usuarioService;

    @Value("${APP_ADMIN_USERNAME:admin}")
    private String adminUsername;

    @Value("${APP_ADMIN_PASSWORD:admin123}")
    private String adminPassword;

    @Value("${APP_ADMIN_ENABLED:true}")
    private boolean adminEnabled;

    public StartupAdminSeeder(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!adminEnabled) {
            return;
        }
        if (adminUsername == null || adminUsername.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        Optional<Usuario> existing = usuarioService.findByUsername(adminUsername);
        if (existing.isEmpty()) {
            usuarioService.createUser(adminUsername, adminPassword, null, "ADMIN");
        }
    }
}
