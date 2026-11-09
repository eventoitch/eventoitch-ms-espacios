package itch.lopez.espacios.service;

import java.util.List;
import itch.lopez.espacios.dto.TipoEspacioDto;
import itch.lopez.espacios.dto.TipoEspacioRequestDto;

public interface TipoEspacioService {
    TipoEspacioDto create(TipoEspacioRequestDto request);
    List<TipoEspacioDto> getAll(Integer estatus);
    TipoEspacioDto getById(Long id);
    TipoEspacioDto update(Long id, TipoEspacioRequestDto request);
    void delete(Long id);
}
