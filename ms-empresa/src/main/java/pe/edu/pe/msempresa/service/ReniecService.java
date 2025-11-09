package pe.edu.pe.msempresa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.edu.pe.msempresa.client.ReniecClient;
import pe.edu.pe.msempresa.dto.ReniecResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReniecService {

    private final ReniecClient reniecClient;

    public ReniecResponse consultarDni(String dni) {
        log.info("Consultando DNI: {}", dni);
        
        // Validar formato de DNI (8 dígitos)
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos numéricos");
        }

        try {
            ReniecResponse response = reniecClient.consultarDni(dni);
            log.info("DNI {} consultado exitosamente: {} {}", dni, response.getNombres(), response.getApellidoPaterno());
            return response;
        } catch (Exception ex) {
            log.error("Error al consultar DNI {}: {}", dni, ex.getMessage());
            throw ex;
        }
    }
}