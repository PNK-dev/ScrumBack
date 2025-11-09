package pe.edu.pe.msempresa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.edu.pe.msempresa.client.SunatClient;
import pe.edu.pe.msempresa.dto.SunatResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class SunatService {

    private final SunatClient sunatClient;

    public SunatResponse consultarRuc(String ruc) {
        log.info("Consultando RUC: {}", ruc);
        
        // Validar formato de RUC (11 dígitos)
        if (ruc == null || !ruc.matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe tener 11 dígitos numéricos");
        }

        try {
            SunatResponse response = sunatClient.consultarRuc(ruc);
            log.info("RUC {} consultado exitosamente: {}", ruc, response.getRazonSocial());
            return response;
        } catch (Exception ex) {
            log.error("Error al consultar RUC {}: {}", ruc, ex.getMessage());
            throw ex;
        }
    }
}