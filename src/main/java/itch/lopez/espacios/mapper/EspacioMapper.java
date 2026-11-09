package itch.lopez.espacios.mapper;

import itch.lopez.espacios.dto.*;
import itch.lopez.espacios.model.*;

public class EspacioMapper {
    public static EspacioDto mapToEspacioDto(Espacio espacio) {
        return new EspacioDto(espacio.getId(), espacio.getNombre(), espacio.getFotoLugar(),
                espacio.getTipo().getId(), espacio.getTipo().getNombre(), espacio.getCapacidad(),
                espacio.getEsAlAireLibre(), espacio.getUbicacionFisica(),
                espacio.getEstado().getId(), espacio.getEstado().getNombre(),
                espacio.getEstado().getPermiteReservas(), espacio.getEstatus());
    }

    public static Espacio mapToEspacio(EspacioRequestDto request,
            TipoEspacio tipo, EstadoEspacio estado) {
        return new Espacio(null, request.getNombre().trim(), null, tipo,
                request.getCapacidad(), request.getEsAlAireLibre(),
                request.getUbicacionFisica().trim(), estado, 1);
    }
}
