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

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import itch.lopez.espacios.dto.*;
import itch.lopez.espacios.service.EspacioService;

@RestController
@RequestMapping("/api/espacios")
@RequiredArgsConstructor
public class EspacioController {
	
    private final EspacioService espacioService;

    @PostMapping
    public ResponseEntity<EspacioDto> create(@Valid @RequestBody EspacioRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(espacioService.create(request));
    }

    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(value = "estatus", required = false) Integer estatus) {
        List<EspacioDto> lista = estatus == null ? espacioService.getAll() : espacioService.getByEstatus(estatus);
        return responderLista(lista, "No hay espacios con el estatus solicitado");
    }

    @GetMapping("/buscar")
    public ResponseEntity<?> buscar(
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "tipo", required = false) String tipo,
            @RequestParam(value = "idTipo", required = false) Long idTipo,
            @RequestParam(value = "estatus", defaultValue = "1") Integer estatus) {
        return responderLista(espacioService.buscar(nombre, tipo, idTipo, estatus),
                "No se encontraron espacios con los filtros indicados");
    }

    @GetMapping("/estatus/{estatus}")
    public ResponseEntity<?> getByEstatus(@PathVariable("estatus") Integer estatus) {
        return responderLista(espacioService.getByEstatus(estatus),
                "No hay espacios con estatus " + estatus);
    }

    @GetMapping("/disponibles")
    public ResponseEntity<?> getDisponibles() {
        return responderLista(espacioService.getDisponibles(), "No hay espacios disponibles");
    }

    @GetMapping("/{id}")
    public ResponseEntity<EspacioDto> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(espacioService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EspacioDto> update(@PathVariable("id") Long id,
            @Valid @RequestBody EspacioRequestDto request) {
        return ResponseEntity.ok(espacioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable("id") Long id) {

        espacioService.delete(id);

        return ResponseEntity.ok(
            Map.of("mensaje", "Espacio eliminado correctamente")
        );
    }

    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EspacioDto> subirFoto(@PathVariable("id") Long id,
            @RequestParam(value = "archivo", required = false) MultipartFile archivo) {
        return ResponseEntity.ok(espacioService.subirFoto(id, archivo));
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<Resource> obtenerFoto(@PathVariable("id") Long id) {
        Resource foto = espacioService.obtenerFoto(id);
        return ResponseEntity.ok().contentType(MediaTypeFactory.getMediaType(foto)
                .orElse(MediaType.APPLICATION_OCTET_STREAM))
                .cacheControl(CacheControl.noStore()).body(foto);
    }

    private ResponseEntity<?> responderLista(List<EspacioDto> lista, String mensaje) {
        return ResponseEntity.ok(lista.isEmpty() ? Map.of("mensaje", mensaje) : lista);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> manejarArchivoGrande(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(413).body(Map.of("mensaje",
                "La carga supera el límite permitido: 5 MB por archivo y 6 MB por petición"));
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
