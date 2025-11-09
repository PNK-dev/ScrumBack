package pe.edu.pe.msempresa.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import pe.edu.pe.msempresa.dto.ReniecResponse;

@Component
public class ReniecClient {

    private final WebClient webClient;
    private final String token;

    public ReniecClient(@Value("${reniec.api.token}") String token) {
        this.token = token;
        this.webClient = WebClient.builder()
                .baseUrl("https://dniruc.apisperu.com/api/v1")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public ReniecResponse consultarDni(String dni) {
        try {
            return webClient.get()
                    .uri("/dni/{dni}?token={token}", dni, token)
                    .retrieve()
                    .bodyToMono(ReniecResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new IllegalArgumentException("Error al consultar DNI: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
        } catch (Exception ex) {
            throw new RuntimeException("Error de conexión con la API de RENIEC", ex);
        }
    }
}