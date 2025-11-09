package pe.edu.pe.mspracticas.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.mspracticas.domain.PasosxPPP;
import pe.edu.pe.mspracticas.service.PasosxPPPService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/pasosxppp")
public class PasosxPPPController {

    @Autowired
    private PasosxPPPService service;

    @GetMapping
    public ResponseEntity<List<PasosxPPP>> readAll() {
        try {
            List<PasosxPPP> list = service.readAll();
            if (list.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/by-practicas/{practicasId}")
    public ResponseEntity<List<PasosxPPP>> byPracticas(@PathVariable("practicasId") Long practicasId) {
        try {
            List<PasosxPPP> list = service.findByPracticasId(practicasId);
            if (list.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/by-pasos/{pasosId}")
    public ResponseEntity<List<PasosxPPP>> byPasos(@PathVariable("pasosId") Long pasosId) {
        try {
            List<PasosxPPP> list = service.findByPasosId(pasosId);
            if (list.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<PasosxPPP> create(@Valid @RequestBody PasosxPPP entity) {
        try {
            PasosxPPP created = service.create(entity);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/init/{practicasId}")
    public ResponseEntity<List<PasosxPPP>> initializeForPracticas(@PathVariable("practicasId") Long practicasId) {
        try {
            List<PasosxPPP> creados = service.initializeForPracticas(practicasId);
            if (creados == null || creados.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(creados, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Endpoint alternativo más semántico: comenzar prácticas
    @PostMapping(path = "/../practicas/{practicasId}/comenzar")
    public ResponseEntity<List<PasosxPPP>> comenzarPracticas(@PathVariable("practicasId") Long practicasId) {
        try {
            List<PasosxPPP> creados = service.initializeForPracticas(practicasId);
            if (creados == null || creados.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(creados, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PasosxPPP> getById(@PathVariable("id") Long id) {
        try {
            Optional<PasosxPPP> opt = service.read(id);
            return opt.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                      .orElseGet(() -> new ResponseEntity<>(HttpStatus.NO_CONTENT));
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody PasosxPPP entity) {
        Optional<PasosxPPP> opt = service.read(id);
        if (opt.isPresent()) {
            return new ResponseEntity<>(service.update(entity), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        try {
            service.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}