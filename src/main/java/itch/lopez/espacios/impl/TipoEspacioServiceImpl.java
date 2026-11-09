package itch.lopez.espacios.impl;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import itch.lopez.espacios.dto.TipoEspacioDto;
import itch.lopez.espacios.dto.TipoEspacioRequestDto;
import itch.lopez.espacios.model.TipoEspacio;
import itch.lopez.espacios.repository.TipoEspacioRepository;
import itch.lopez.espacios.repository.EspacioRepository;
import itch.lopez.espacios.service.TipoEspacioService;

@Service @RequiredArgsConstructor @Transactional
public class TipoEspacioServiceImpl implements TipoEspacioService {
    private final TipoEspacioRepository repository;
    private final EspacioRepository espacioRepository;

    @Override
    public TipoEspacioDto create(TipoEspacioRequestDto request) {
        TipoEspacio entidad = repository.findByNombreIgnoreCase(request.getNombre().trim())
                .orElse(null);
        if (entidad != null && Integer.valueOf(1).equals(entidad.getEstatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un tipo de espacio activo con ese nombre");
        }
        if (entidad == null) entidad = new TipoEspacio();
        copiar(entidad, request);
        entidad.setEstatus(1);
        return toDto(repository.save(entidad));
    }

    @Override @Transactional(readOnly = true)
    public List<TipoEspacioDto> getAll(Integer estatus) {
        validarEstatus(estatus);
        return repository.findByEstatusOrderByNombreAsc(estatus).stream()
                .map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public TipoEspacioDto getById(Long id) {
        return toDto(buscarActivo(id));
    }

    @Override
    public TipoEspacioDto update(Long id, TipoEspacioRequestDto request) {
        TipoEspacio entidad = buscarActivo(id);
        repository.findByNombreIgnoreCase(request.getNombre().trim())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe otro tipo de espacio con ese nombre");
                });
        copiar(entidad, request);
        return toDto(repository.save(entidad));
    }

    @Override
    public void delete(Long id) {
        TipoEspacio entidad = buscarActivo(id);
        if (espacioRepository.existsByTipo_IdAndEstatus(id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede desactivar: hay espacios activos que utilizan este tipo");
        }
        entidad.setEstatus(0);
        repository.save(entidad);
    }

    private TipoEspacio buscarActivo(Long id) {
        return repository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró un tipo de espacio activo con id " + id));
    }

    private void copiar(TipoEspacio entidad, TipoEspacioRequestDto request) {
        entidad.setNombre(request.getNombre().trim());
        entidad.setDescripcion(request.getDescripcion() == null ? "" : request.getDescripcion().trim());
    }

    private TipoEspacioDto toDto(TipoEspacio entidad) {
        return new TipoEspacioDto(entidad.getId(), entidad.getNombre(),
                entidad.getDescripcion(), entidad.getEstatus());
    }

    private void validarEstatus(Integer estatus) {
        if (estatus == null || (estatus != 0 && estatus != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estatus debe ser 0 (inactivo) o 1 (activo)");
        }
    }
}
