package itch.lopez.espacios.controller;

import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import itch.lopez.espacios.dto.EstadoEspacioDto;
import itch.lopez.espacios.dto.EstadoEspacioRequestDto;
import itch.lopez.espacios.service.EstadoEspacioService;

@RestController
@RequestMapping("/api/estados-espacio")
@RequiredArgsConstructor
public class EstadoEspacioController {
    private final EstadoEspacioService service;

    @PostMapping
    public ResponseEntity<EstadoEspacioDto> create(@Valid @RequestBody EstadoEspacioRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(value = "estatus", defaultValue = "1") Integer estatus) {
        List<EstadoEspacioDto> lista = service.getAll(estatus);
        return ResponseEntity.ok(lista.isEmpty()
                ? Map.of("mensaje", "No hay registros del catálogo con estatus " + estatus) : lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoEspacioDto> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstadoEspacioDto> update(@PathVariable("id") Long id,
            @Valid @RequestBody EstadoEspacioRequestDto request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> manejarError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensaje",
                ex.getReason() == null ? "No se pudo completar la solicitud" : ex.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> manejarValidaciones(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", "Revisa los datos enviados", "errores", errores));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<?> manejarFormato(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("mensaje",
                "Revisa el JSON y los parámetros: los identificadores deben ser números y el estatus 0 o 1"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> manejarConflicto(DataIntegrityViolationException ex) {
        return ResponseEntity.status(409).body(Map.of("mensaje",
                "Los datos entran en conflicto con otro registro o una relación existente"));
    }
}
