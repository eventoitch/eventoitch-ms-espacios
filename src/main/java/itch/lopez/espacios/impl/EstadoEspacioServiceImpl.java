package itch.lopez.espacios.impl;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import itch.lopez.espacios.dto.EstadoEspacioDto;
import itch.lopez.espacios.dto.EstadoEspacioRequestDto;
import itch.lopez.espacios.model.EstadoEspacio;
import itch.lopez.espacios.repository.EstadoEspacioRepository;
import itch.lopez.espacios.repository.EspacioRepository;
import itch.lopez.espacios.service.EstadoEspacioService;

@Service @RequiredArgsConstructor @Transactional
public class EstadoEspacioServiceImpl implements EstadoEspacioService {
    private final EstadoEspacioRepository repository;
    private final EspacioRepository espacioRepository;

    @Override
    public EstadoEspacioDto create(EstadoEspacioRequestDto request) {
        EstadoEspacio entidad = repository.findByNombreIgnoreCase(request.getNombre().trim())
                .orElse(null);
        if (entidad != null && Integer.valueOf(1).equals(entidad.getEstatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un estado del espacio activo con ese nombre");
        }
        if (entidad == null) entidad = new EstadoEspacio();
        copiar(entidad, request);
        entidad.setEstatus(1);
        return toDto(repository.save(entidad));
    }

    @Override @Transactional(readOnly = true)
    public List<EstadoEspacioDto> getAll(Integer estatus) {
        validarEstatus(estatus);
        return repository.findByEstatusOrderByNombreAsc(estatus).stream()
                .map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public EstadoEspacioDto getById(Long id) {
        return toDto(buscarActivo(id));
    }

    @Override
    public EstadoEspacioDto update(Long id, EstadoEspacioRequestDto request) {
        EstadoEspacio entidad = buscarActivo(id);
        repository.findByNombreIgnoreCase(request.getNombre().trim())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe otro estado del espacio con ese nombre");
                });
        copiar(entidad, request);
        return toDto(repository.save(entidad));
    }

    @Override
    public void delete(Long id) {
        EstadoEspacio entidad = buscarActivo(id);
        if (espacioRepository.existsByEstado_IdAndEstatus(id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede desactivar: hay espacios activos que utilizan este estado");
        }
        entidad.setEstatus(0);
        repository.save(entidad);
    }

    private EstadoEspacio buscarActivo(Long id) {
        return repository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró un estado del espacio activo con id " + id));
    }

    private void copiar(EstadoEspacio entidad, EstadoEspacioRequestDto request) {
        entidad.setNombre(request.getNombre().trim());
        entidad.setDescripcion(request.getDescripcion() == null ? "" : request.getDescripcion().trim());
        entidad.setPermiteReservas(request.getPermiteReservas());
    }

    private EstadoEspacioDto toDto(EstadoEspacio entidad) {
        return new EstadoEspacioDto(entidad.getId(), entidad.getNombre(),
                entidad.getDescripcion(), entidad.getPermiteReservas(), entidad.getEstatus());
    }

    private void validarEstatus(Integer estatus) {
        if (estatus == null || (estatus != 0 && estatus != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estatus debe ser 0 (inactivo) o 1 (activo)");
        }
    }
}
