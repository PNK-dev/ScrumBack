package pe.edu.pe.msformularios.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.pe.msformularios.application.dto.FormularioRequestDTO;
import pe.edu.pe.msformularios.application.dto.FormularioResponseDTO;
import pe.edu.pe.msformularios.application.dto.PreguntaRequestDTO; // Importar DTO de Pregunta
import pe.edu.pe.msformularios.domain.OpcionPregunta;
import pe.edu.pe.msformularios.service.FormularioService;
import pe.edu.pe.msformularios.domain.Formulario; // Corregido: asumido entity
import pe.edu.pe.msformularios.domain.OpcionPregunta; // Corregido: asumido entity
import pe.edu.pe.msformularios.domain.Pregunta; // Corregido: asumido entity
import pe.edu.pe.msformularios.repository.FormularioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List; // Importar List

@Service
public class FormularioServiceImpl implements FormularioService {

    private final FormularioRepository formularioRepository;

    @Autowired
    public FormularioServiceImpl(FormularioRepository formularioRepository) {
        this.formularioRepository = formularioRepository;
    }

    // ======================================================
    // MÉTODO 1: CREAR FORMULARIO (POST)
    // ======================================================
    @Override
    @Transactional
    public FormularioResponseDTO crearFormulario(FormularioRequestDTO dto) {

        // 1. Crear la entidad Formulario
        Formulario formulario = Formulario.builder()
                .titulo(dto.titulo())
                .descripcion(dto.descripcion())
                .fechaCreacion(LocalDateTime.now())
                .build();

        // 2. Mapear y adjuntar las Preguntas y Opciones
        if (dto.preguntas() != null) {
            dto.preguntas().forEach(preguntaDTO -> {
                Pregunta pregunta = crearPreguntaDesdeDTO(preguntaDTO, formulario);
                formulario.getPreguntas().add(pregunta);
            });
        }

        // 3. Guardar en la base de datos
        Formulario formularioGuardado = formularioRepository.save(formulario);

        // 4. Mapear a DTO de respuesta
        return FormularioResponseDTO.fromEntity(formularioGuardado);
    }

    // ======================================================
    // MÉTODO 2: OBTENER FORMULARIO (GET)
    // ======================================================
    @Override
    @Transactional(readOnly = true)
    public FormularioResponseDTO obtenerFormularioPorId(Long id) {

        Formulario formulario = formularioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formulario con ID " + id + " no encontrado")
                );

        return FormularioResponseDTO.fromEntity(formulario);
    }

    // ======================================================
    // MÉTODO 3: ACTUALIZAR FORMULARIO (PUT)
    // ======================================================
    @Override
    @Transactional
    public FormularioResponseDTO actualizarFormulario(Long id, FormularioRequestDTO dto) {

        // 1. Cargar el formulario existente
        Formulario formularioExistente = formularioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formulario con ID " + id + " no encontrado para actualizar")
                );

        // 2. Mapear campos básicos
        formularioExistente.setTitulo(dto.titulo());
        formularioExistente.setDescripcion(dto.descripcion());

        // 3. Gestionar la lista de PREGUNTAS (Creación, Actualización y Eliminación)

        List<Pregunta> preguntasExistentes = formularioExistente.getPreguntas();

        // Obtener los IDs de las preguntas que deben mantenerse/actualizarse
        List<Long> idsPreguntasEnDTO = dto.preguntas().stream()
                .map(PreguntaRequestDTO::id)
                .filter(java.util.Objects::nonNull)
                .toList();

        // === Lógica de Eliminación de Preguntas ===
        // Elimina las preguntas de la colección que NO están en el DTO.
        // orphanRemoval=true se encargará de eliminarlas de la base de datos.
        preguntasExistentes.removeIf(pregunta ->
                !idsPreguntasEnDTO.contains(pregunta.getId())
        );

        // === Lógica de Actualización y Creación de Preguntas ===
        dto.preguntas().forEach(preguntaDTO -> {
            if (preguntaDTO.id() != null) {
                // UPDATE: Buscar y actualizar pregunta existente
                preguntasExistentes.stream()
                        .filter(p -> p.getId().equals(preguntaDTO.id()))
                        .findFirst()
                        .ifPresent(p -> {
                            p.setTextoPregunta(preguntaDTO.textoPregunta());
                            p.setTipoPregunta(preguntaDTO.tipoPregunta());

                            // === LÓGICA DE ACTUALIZACIÓN DE OPCIONES (ANIDADA) ===
                            // 1. Borrar todas las opciones existentes. JPA las elimina.
                            p.getOpciones().clear();

                            // 2. Recrear y añadir las nuevas opciones del DTO
                            if (preguntaDTO.opciones() != null) {
                                preguntaDTO.opciones().forEach(opcionTexto -> {
                                    OpcionPregunta opcion = OpcionPregunta.builder()
                                            .textoOpcion(opcionTexto)
                                            .pregunta(p)
                                            .build();
                                    p.getOpciones().add(opcion);
                                });
                            }
                            // ===================================================
                        });
            } else {
                // CREATE (Nueva Pregunta): Crear la nueva entidad y añadirla a la lista
                Pregunta nuevaPregunta = crearPreguntaDesdeDTO(preguntaDTO, formularioExistente);
                formularioExistente.getPreguntas().add(nuevaPregunta);
            }
        });

        // 4. Guardar los cambios (JPA aplica todas las actualizaciones, creaciones y eliminaciones)
        Formulario formularioActualizado = formularioRepository.save(formularioExistente);

        return FormularioResponseDTO.fromEntity(formularioActualizado);
    }
    @Override
    @Transactional
    public void eliminarFormulario(Long id) {

        // 1. Verificar si el formulario existe
        if (!formularioRepository.existsById(id)) {
            // Si no existe, lanza 404 Not Found
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Formulario con ID " + id + " no encontrado para eliminar"
            );
        }

        // 2. Eliminar el formulario por ID.
        // La configuración CascadeType.ALL y orphanRemoval=true se encargará
        // de borrar las preguntas y opciones relacionadas automáticamente.
        formularioRepository.deleteById(id);
    }

    // ======================================================
    // MÉTODO AUXILIAR: CREAR PREGUNTA CON OPCIONES
    // ======================================================
    private Pregunta crearPreguntaDesdeDTO(PreguntaRequestDTO dto, Formulario formulario) {
        Pregunta pregunta = Pregunta.builder()
                .textoPregunta(dto.textoPregunta())
                .tipoPregunta(dto.tipoPregunta())
                .formulario(formulario)
                .build();

        if (dto.opciones() != null) {
            dto.opciones().forEach(opcionTexto -> {
                OpcionPregunta opcion = OpcionPregunta.builder()
                        .textoOpcion(opcionTexto)
                        .pregunta(pregunta)
                        .build();
                pregunta.getOpciones().add(opcion);
            });
        }
        return pregunta;
    }
}