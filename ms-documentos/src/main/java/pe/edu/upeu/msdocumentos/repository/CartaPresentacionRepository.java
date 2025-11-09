package pe.edu.upeu.msdocumentos.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;

@Repository
public interface CartaPresentacionRepository extends MongoRepository<CartaPresentacion, String> {
}

