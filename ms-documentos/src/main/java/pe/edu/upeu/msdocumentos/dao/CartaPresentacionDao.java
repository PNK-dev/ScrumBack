package pe.edu.upeu.msdocumentos.dao;

import java.util.List;
import java.util.Optional;

import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;

public interface CartaPresentacionDao {
    CartaPresentacion save(CartaPresentacion carta);
    Optional<CartaPresentacion> findById(String id);
    List<CartaPresentacion> findAll();
    void deleteById(String id); 
}

