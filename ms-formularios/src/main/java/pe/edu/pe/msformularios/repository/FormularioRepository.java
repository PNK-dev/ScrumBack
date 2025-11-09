package pe.edu.pe.msformularios.repository;

import pe.edu.pe.msformularios.domain.Formulario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// La interfaz extiende JpaRepository<[Clase Entidad], [Tipo de la Clave Primaria]>
@Repository
public interface FormularioRepository extends JpaRepository<Formulario, Long> {
    // Aquí puedes añadir métodos de búsqueda personalizados si los necesitas,
    // por ejemplo: Formulario findByTitulo(String titulo);
}