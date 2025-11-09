package pe.edu.pe.msempresa.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class UsersClient {

    private final WebClient webClient;

    public UsersClient() {
        // Call through API Gateway; adjust base URL if using discovery name
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:8090/ms-usuarios")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public MeResponse me(String bearerToken) {
        try {
            return webClient.get()
                    .uri("/api/me")
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .retrieve()
                    .bodyToMono(MeResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new IllegalArgumentException("Token inválido o sin permisos: " + ex.getStatusCode());
        }
    }

    public record MeResponse(Long idEstudiante, String codigo, String estado, String ciclo, Persona persona) {}
    public record Persona(Long idPersona, String nombres, String apellidoPaterno, String apellidoMaterno, String documento) {}
}
