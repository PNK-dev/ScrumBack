package pe.edu.upeu.msdocumentos.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;

public interface CartaPresentacionService {
    CartaPresentacion create(CartaPresentacion carta);
    Optional<CartaPresentacion> getById(String id);
    List<CartaPresentacion> getAll();
    Optional<CartaPresentacion> update(String id, CartaPresentacion carta);
    void delete(String id);

    byte[] generarPdfDesdeId(String id) throws IOException;
    byte[] generarPdfDesdePayload(Map<String, Object> payload) throws IOException;
}

