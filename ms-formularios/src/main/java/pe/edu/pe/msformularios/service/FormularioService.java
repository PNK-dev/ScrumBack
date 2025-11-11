package pe.edu.pe.msformularios.service;

import pe.edu.pe.msformularios.application.dto.FormularioRequestDTO;
import pe.edu.pe.msformularios.application.dto.FormularioResponseDTO;

public interface FormularioService {

    /**
     * Crea un nuevo formulario y su estructura de preguntas/opciones.
     * @param dto El objeto de datos recibido desde el capa Controller.
     * @return El objeto de respuesta con el ID asignado.
     */
    FormularioResponseDTO crearFormulario(FormularioRequestDTO dto);
    FormularioResponseDTO obtenerFormularioPorId(Long id);
    FormularioResponseDTO actualizarFormulario(Long id, FormularioRequestDTO dto);

    // Nuevo método: Eliminar un formulario por su ID
    void eliminarFormulario(Long id);
}