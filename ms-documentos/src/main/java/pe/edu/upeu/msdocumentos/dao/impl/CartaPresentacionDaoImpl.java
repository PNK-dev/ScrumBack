package pe.edu.upeu.msdocumentos.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import pe.edu.upeu.msdocumentos.dao.CartaPresentacionDao;
import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;
import pe.edu.upeu.msdocumentos.repository.CartaPresentacionRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class CartaPresentacionDaoImpl implements CartaPresentacionDao {

    private final CartaPresentacionRepository repository;

    @Override
    public CartaPresentacion save(CartaPresentacion carta) {
        return repository.save(carta);
    }

    @Override
    public Optional<CartaPresentacion> findById(String id) {
        return repository.findById(id);
    }

    @Override
    public List<CartaPresentacion> findAll() {
        return repository.findAll();
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }
}

