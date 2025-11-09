package pe.edu.pe.msempresa.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import pe.edu.pe.msempresa.dto.SunatResponse;

@Component
public class SunatClient {

    private final WebClient webClient;
    private final String token;

    public SunatClient(@Value("${sunat.api.token}") String token) {
        this.token = token;
        this.webClient = WebClient.builder()
                .baseUrl("https://dniruc.apisperu.com/api/v1")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public SunatResponse consultarRuc(String ruc) {
        try {
            return webClient.get()
                    .uri("/ruc/{ruc}?token={token}", ruc, token)
                    .retrieve()
                    .bodyToMono(SunatResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new IllegalArgumentException("Error al consultar RUC: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
        } catch (Exception ex) {
            throw new RuntimeException("Error de conexión con la API de SUNAT", ex);
        }
    }
}