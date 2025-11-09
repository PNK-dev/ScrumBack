package pe.edu.pe.mspracticas.controller;

import jakarta.validation.Valid;
import pe.edu.pe.mspracticas.domain.Practicas;
import pe.edu.pe.mspracticas.service.PracticasService;
import pe.edu.pe.mspracticas.repository.PracticasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;
import java.util.Arrays;

import java.util.List;
import java.util.Optional;

import pe.edu.pe.mspracticas.enums.EstadoPracticas;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.service.PasosxPPPService;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.domain.Empresa;
import pe.edu.pe.mspracticas.domain.DocumentoEntrega;
import pe.edu.pe.mspracticas.repository.PasosxPPPRepository;
import pe.edu.pe.mspracticas.repository.DocumentoEntregaRepository;
import pe.edu.pe.mspracticas.dto.RegistrarEntregaRequest;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("api/practicas")
public class PracticasController {

    @Autowired
    private PracticasService practicasService;

    @Autowired
    private PracticasRepository practicasRepository;

    @Autowired
    private PasosxPPPRepository pasosxPPPRepository;

    @Autowired
    private DocumentoEntregaRepository documentoEntregaRepository;

    @Autowired
    private PasosxPPPService pasosxPPPService;

    private final WebClient usersClient = WebClient.builder()
            .baseUrl("http://localhost:8093")
            .build();

    @GetMapping
    public ResponseEntity<List<Practicas>> readAll(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        try {
            // Si viene JWT, devolver solo las prácticas del usuario
            if (authorization != null && authorization.startsWith("Bearer ")) {
                var meEntity = usersClient.get()
                        .uri("/api/me")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .retrieve()
                        .toEntity(Map.class)
                        .block();

                if (meEntity == null || meEntity.getStatusCode().is4xxClientError() || meEntity.getBody() == null) {
                    return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
                }

                Object codigoObj = meEntity.getBody().get("codigo");
                if (codigoObj == null) {
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                String codigo = String.valueOf(codigoObj);
                List<Practicas> practicass = practicasRepository.findByCodigoEstudianteOrderByFechaSolicitudDesc(codigo);
                return practicass.isEmpty() ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                        : new ResponseEntity<>(practicass, HttpStatus.OK);
            }

            // Sin JWT, devolver listado general
            List<Practicas> practicass = practicasService.readAll();
            return practicass.isEmpty() ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                    : new ResponseEntity<>(practicass, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // PROXY: Descargar PDF por nombrecorto sin exponer archivoId
    @GetMapping(path = "/{practicaId}/pasos/documentos/pdf")
    public ResponseEntity<byte[]> descargarPdfPorNombrecorto(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable("practicaId") Long practicaId,
            @RequestParam("nombrecorto") String nombrecorto) {
        try {
            if (nombrecorto == null || nombrecorto.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            RestClient rc = RestClient.builder().build();
            ResponseEntity<byte[]> entity = rc.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("http")
                            .host("ms-documentos")
                            .path("/api/archivos/latest/download")
                            .queryParam("practicaId", practicaId)
                            .queryParam("tipoDocumento", nombrecorto)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, authorization != null ? authorization : "")
                    .retrieve()
                    .toEntity(byte[].class);
            return ResponseEntity.status(entity.getStatusCode())
                    .headers(entity.getHeaders())
                    .body(entity.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // PROXY: Descargar PDF por pasoId sin exponer archivoId
    @GetMapping(path = "/{practicaId}/pasos/{pasoId}/documentos/pdf")
    public ResponseEntity<byte[]> descargarPdfPorPasoId(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable("practicaId") Long practicaId,
            @PathVariable("pasoId") Long pasoId) {
        try {
            RestClient rc = RestClient.builder().build();
            ResponseEntity<byte[]> entity = rc.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("http")
                            .host("ms-documentos")
                            .path("/api/archivos/latest/download")
                            .queryParam("practicaId", practicaId)
                            .queryParam("pasoId", pasoId)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, authorization != null ? authorization : "")
                    .retrieve()
                    .toEntity(byte[].class);
            return ResponseEntity.status(entity.getStatusCode())
                    .headers(entity.getHeaders())
                    .body(entity.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    // Listar PPP cuya validación de empresa (paso VALIDACION_EMPRESA) está ACTIVO (equivale a 'validado')
    @GetMapping("/empresa-validada")
    public ResponseEntity<List<Practicas>> empresaValidada(
            @RequestParam(value = "nombrecorto", defaultValue = "VALIDACION_EMPRESA") String nombrecorto,
            @RequestParam(value = "estadoPaso", required = false) Estado estadoPaso) {
        try {
            Estado estado = (estadoPaso == null) ? Estado.ACTIVO : estadoPaso;
            List<Practicas> lista = practicasRepository.findEmpresaValidadaPorPaso(estado, nombrecorto);
            if (lista == null || lista.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(lista, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Listar PPP que aún faltan validar empresa (paso VALIDACION_EMPRESA distinto de ACTIVO)
    @GetMapping("/empresa-no-validada")
    public ResponseEntity<List<Practicas>> empresaNoValidada(
            @RequestParam(value = "nombrecorto", defaultValue = "VALIDACION_EMPRESA") String nombrecorto,
            @RequestParam(value = "estadoPaso", required = false) Estado estadoPaso) {
        try {
            Estado estado = (estadoPaso == null) ? Estado.ACTIVO : estadoPaso;
            List<Practicas> lista = practicasRepository.findEmpresaNoValidadaPorPaso(estado, nombrecorto);
            if (lista == null || lista.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(lista, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Practicas practicas,
                                            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        try {
            // Requerir JWT y obtener codigo del usuario autenticado
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            var meEntity = usersClient.get()
                    .uri("/api/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .toEntity(Map.class)
                    .block();

            if (meEntity == null || meEntity.getStatusCode().is4xxClientError() || meEntity.getBody() == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            Object codigoObj = meEntity.getBody().get("codigo");
            if (codigoObj == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            String codigo = String.valueOf(codigoObj);

            // Forzar el codigoEstudiante desde el token e ignorar cualquier valor del body
            if (practicas == null) practicas = new Practicas();
            practicas.setCodigoEstudiante(codigo);

            Practicas practicasCreated = practicasService.create(practicas);
            return new ResponseEntity<>(practicasCreated, HttpStatus.CREATED);
        } catch (IllegalStateException e) {
            // Construir una respuesta clara para el frontend
            try {
                // Buscar la práctica existente para este estudiante y devolver su ID si existe
                java.util.List<pe.edu.pe.mspracticas.enums.EstadoPracticas> noPermitidos = java.util.List.of(
                        pe.edu.pe.mspracticas.enums.EstadoPracticas.ACTIVO,
                        pe.edu.pe.mspracticas.enums.EstadoPracticas.OBSERVADO
                );
                java.util.List<Practicas> existentes = practicasRepository.findByCodigoEstudianteOrderByFechaSolicitudDesc(
                        practicas != null ? practicas.getCodigoEstudiante() : null
                );
                Long existenteId = (existentes != null && !existentes.isEmpty()) ? existentes.get(0).getIdPracticas() : null;
                java.util.Map<String, Object> body = new java.util.HashMap<>();
                body.put("message", "Práctica en curso. No se puede crear otra.");
                if (existenteId != null) body.put("idPracticas", existenteId);
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .header("X-Error", e.getMessage())
                        .body(body);
            } catch (Exception ignore) {
                java.util.Map<String, Object> body = java.util.Map.of("message", "Práctica en curso. No se puede crear otra.");
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .header("X-Error", e.getMessage())
                        .body(body);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Practicas> getById(@PathVariable("id") Long id) {
        try {
            Practicas practicas = practicasService.read(id).get();
            return new ResponseEntity<>(practicas, HttpStatus.OK);
        }catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Listar PPP que ya tienen al menos una empresa asociada (para Secretaría)
    @GetMapping("/con-empresa")
    public ResponseEntity<List<Practicas>> conEmpresa(
            @RequestParam(value = "estados", required = false) List<EstadoPracticas> estados) {
        try {
            List<EstadoPracticas> filtro = estados == null || estados.isEmpty()
                    ? Arrays.asList(EstadoPracticas.PORVALIDAR, EstadoPracticas.ACTIVO, EstadoPracticas.OBSERVADO)
                    : estados;
            List<Practicas> lista = practicasRepository.findConEmpresaYEstadoIn(filtro);
            if (lista == null || lista.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(lista, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}/empresas")
    public ResponseEntity<java.util.Set<Empresa>> getEmpresas(@PathVariable("id") Long id) {
        try {
            Optional<Practicas> opt = practicasService.read(id);
            if (opt.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            java.util.Set<Empresa> empresas = opt.get().getEmpresas();
            if (empresas == null || empresas.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(empresas, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Practicas> delete(@PathVariable("id") Long id) {
        try {
            practicasService.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/empresa/validar")
    public ResponseEntity<?> validarEmpresaPaso(@PathVariable("id") Long id,
                                                @RequestParam(value = "nombrecorto", defaultValue = "VALIDACION_EMPRESA") String nombrecorto) {
        try {
            Optional<Practicas> opt = practicasService.read(id);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("message", "Práctica no encontrada"));
            }
            Practicas p = opt.get();
            long empresasCount = 0;
            try {
                empresasCount = practicasRepository.countEmpresasByPracticaId(p.getIdPracticas());
            } catch (Exception ignore) {}
            if (empresasCount <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(java.util.Map.of("message", "Debe asociar una empresa antes de validar"));
            }
            var pxpOpt = pasosxPPPRepository
                    .findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_NombrecortoIgnoreCase(id, nombrecorto);
            if (pxpOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("message", "Paso de validación de empresa no encontrado"));
            }
            PasosxPPP pxp = pxpOpt.get();
            pxp.setEstado(Estado.ACTIVO);
            pasosxPPPRepository.save(pxp);
            java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
            body.put("message", "Empresa validada correctamente");
            body.put("practicaId", p.getIdPracticas());
            body.put("pasoId", pxp.getIdPassosXPPP());
            body.put("nombrecorto", nombrecorto);
            body.put("estadoPaso", Estado.ACTIVO.name());
            return new ResponseEntity<>(body, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("message", "Ocurrió un error inesperado. Intenta nuevamente.",
                            "error", e.getClass().getSimpleName()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody Practicas practicas) {

        Optional<Practicas> practicasOptional = practicasService.read(id);
        if (practicasOptional.isPresent()) {
            return new ResponseEntity<>(practicasService.update(practicas), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<Practicas>> readActivos() {
        try {
            List<Practicas> practicass = practicasService.findByEstado(EstadoPracticas.ACTIVO);
            if (practicass.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(practicass, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(params = "estado")
    public ResponseEntity<List<Practicas>> byEstado(@RequestParam("estado") EstadoPracticas estado) {
        try {
            List<Practicas> practicass = practicasService.findByEstado(estado);
            if (practicass.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(practicass, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Obtener documento de un paso específico (para recuperar datos guardados)
    @GetMapping(path = "/{practicaId}/pasos/documentos")
    public ResponseEntity<?> obtenerDocumentoPorNombrecorto(@PathVariable("practicaId") Long practicaId,
                                                            @RequestParam("nombrecorto") String nombrecorto) {
        try {
            Optional<PasosxPPP> opt = pasosxPPPRepository
                    .findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_NombrecortoIgnoreCase(practicaId, nombrecorto);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("message", "Paso no encontrado"));
            }
            PasosxPPP pxp = opt.get();
            Optional<DocumentoEntrega> docOpt = documentoEntregaRepository
                    .findFirstByPasosxPPP_IdPassosXPPPOrderByFechaRegistroDesc(pxp.getIdPassosXPPP());
            if (docOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("message", "No hay documento registrado para este paso"));
            }
            return new ResponseEntity<>(docOpt.get(), HttpStatus.OK);
        } catch (Exception e) {
            java.util.Map<String, Object> errorResp = new java.util.LinkedHashMap<>();
            errorResp.put("message", "Ocurrió un error inesperado.");
            errorResp.put("error", e.getClass().getSimpleName());
            errorResp.put("details", e.getMessage() != null ? e.getMessage() : "Sin detalles");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    // Variante por nombrecorto (ej. CARTA_PRESENTACION): resuelve pasoId internamente
    @PostMapping(path = "/{practicaId}/pasos/documentos")
    public ResponseEntity<?> registrarEntregaDocumentoPorNombrecorto(@PathVariable("practicaId") Long practicaId,
                                                                     @RequestParam("nombrecorto") String nombrecorto,
                                                                     @RequestBody RegistrarEntregaRequest body) {
        try {
            if (nombrecorto == null || nombrecorto.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(java.util.Map.of("message", "nombrecorto es requerido"));
            }
            Optional<PasosxPPP> opt = pasosxPPPRepository
                    .findFirstByPasosxPPPS_IdPracticasAndPracticasPasosxPPP_NombrecortoIgnoreCase(practicaId, nombrecorto);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("message", "Paso no encontrado para la práctica y nombrecorto"));
            }
            PasosxPPP pxp = opt.get();
            
            // Guardar el archivoId en PasosxPPP
            pxp.setPdfId(body != null ? body.getArchivoId() : null);
            pasosxPPPRepository.save(pxp);
            
            // Guardar toda la información del documento en DocumentoEntrega
            DocumentoEntrega documento = new DocumentoEntrega();
            documento.setPasosxPPP(pxp);
            documento.setArchivoId(body != null ? body.getArchivoId() : null);
            documento.setTipoDocumento(body != null ? body.getTipoDocumento() : null);
            documento.setFilename(body != null ? body.getFilename() : null);
            documento.setContentType(body != null ? body.getContentType() : null);
            documento.setSizeBytes(body != null ? body.getSizeBytes() : null);
            documento.setNumeroCarta(body != null ? body.getNumeroCarta() : null);
            documento.setDestinatarioEmpresa(body != null ? body.getDestinatarioEmpresa() : null);
            documento.setDestinatarioNombre(body != null ? body.getDestinatarioNombre() : null);
            documento.setDestinatarioCargo(body != null ? body.getDestinatarioCargo() : null);
            documento.setAlumnoCodigo(body != null ? body.getAlumnoCodigo() : null);
            documento.setMetadata(body != null ? body.getMetadata() : null);
            DocumentoEntrega documentoGuardado = documentoEntregaRepository.save(documento);
            
            java.util.Map<String, Object> resp = new java.util.LinkedHashMap<>();
            resp.put("message", "Documento registrado en el paso por nombrecorto");
            resp.put("practicaId", practicaId);
            resp.put("nombrecorto", nombrecorto);
            resp.put("archivoId", body != null ? body.getArchivoId() : null);
            resp.put("pasoId", pxp.getPracticasPasosxPPP() != null ? pxp.getPracticasPasosxPPP().getIdPasos() : null);
            resp.put("documentoEntregaId", documentoGuardado.getIdDocumentoEntrega());
            return new ResponseEntity<>(resp, HttpStatus.OK);
        } catch (Exception e) {
            java.util.Map<String, Object> errorResp = new java.util.LinkedHashMap<>();
            errorResp.put("message", "Ocurrió un error inesperado.");
            errorResp.put("error", e.getClass().getSimpleName());
            errorResp.put("details", e.getMessage() != null ? e.getMessage() : "Sin detalles");
            e.printStackTrace(); // Log completo en consola
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }
}