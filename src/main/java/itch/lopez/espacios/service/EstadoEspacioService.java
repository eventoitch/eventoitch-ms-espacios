package itch.lopez.espacios.service;

import java.util.List;
import itch.lopez.espacios.dto.EstadoEspacioDto;
import itch.lopez.espacios.dto.EstadoEspacioRequestDto;

public interface EstadoEspacioService {
    EstadoEspacioDto create(EstadoEspacioRequestDto request);
    List<EstadoEspacioDto> getAll(Integer estatus);
    EstadoEspacioDto getById(Long id);
    EstadoEspacioDto update(Long id, EstadoEspacioRequestDto request);
    void delete(Long id);
}
