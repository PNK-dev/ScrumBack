package pe.edu.pe.msempresa.controller;

import jakarta.validation.Valid;
import pe.edu.pe.msempresa.domain.Empresa;
import pe.edu.pe.msempresa.service.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import pe.edu.pe.msempresa.client.UsersClient;

@RestController
@RequestMapping("api/empresa")
public class EmpresaController {

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private UsersClient usersClient;

    @GetMapping
    public ResponseEntity<List<Empresa>> readAll() {
        try {
            List<Empresa> empresas = empresaService.readAll();
            if (empresas.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(empresas, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Empresa empresa) {
        try {
            return new ResponseEntity<>(empresaService.create(empresa), HttpStatus.CREATED);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empresa> getById(@PathVariable("id") Long id) {
        try {
            Empresa empresa = empresaService.read(id).get();
            return new ResponseEntity<>(empresa, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Empresa> delete(@PathVariable("id") Long id) {
        try {
            empresaService.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody Empresa empresa) {
        try {
            Optional<Empresa> empresaOptional = empresaService.read(id);
            if (empresaOptional.isPresent()) {
                empresa.setIdEmpresa(id);
                return new ResponseEntity<>(empresaService.update(empresa), HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/activas")
    public ResponseEntity<List<Empresa>> readAllActivas() {
        List<Empresa> empresas = empresaService.readAllActivas();
        return empresas.isEmpty() ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                : new ResponseEntity<>(empresas, HttpStatus.OK);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Empresa>> search(
            @RequestParam("nombre") String nombre,
            @RequestParam(value = "estado", required = false) String estado) {
        try {
            List<Empresa> empresas = (estado == null || estado.isBlank())
                    ? empresaService.searchByNombre(nombre)
                    : empresaService.searchByNombreAndEstado(nombre, estado);
            return empresas.isEmpty() ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                    : new ResponseEntity<>(empresas, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/by-ruc/{ruc}")
    public ResponseEntity<Empresa> getByRuc(@PathVariable("ruc") String ruc) {
        try {
            return empresaService.findByRuc(ruc)
                    .map(emp -> new ResponseEntity<>(emp, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/seleccionar")
    public ResponseEntity<?> seleccionar(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam("ruc") String ruc) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return new ResponseEntity<>("Missing Bearer token", HttpStatus.UNAUTHORIZED);
            }
            var me = usersClient.me(authorization);
            if (me == null || me.codigo() == null) {
                return new ResponseEntity<>("Unable to resolve student from token", HttpStatus.BAD_REQUEST);
            }
            String nombre = null;
            if (me.persona() != null) {
                String apellidos = String.join(" ",
                        me.persona().apellidoPaterno() == null ? "" : me.persona().apellidoPaterno(),
                        me.persona().apellidoMaterno() == null ? "" : me.persona().apellidoMaterno()).trim();
                nombre = ((me.persona().nombres() == null ? "" : me.persona().nombres()) + " " + apellidos).trim();
            }
            empresaService.seleccionar(ruc, me.codigo(), nombre);
            return new ResponseEntity<>(HttpStatus.ACCEPTED);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}