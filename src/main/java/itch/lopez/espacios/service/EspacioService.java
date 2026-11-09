package itch.lopez.espacios.service;

import java.util.List;

import itch.lopez.espacios.dto.EspacioDto;
import itch.lopez.espacios.dto.EspacioRequestDto;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

public interface EspacioService {
	
	//Registrar un espacio o reactivar uno existente que esté inactivo
    EspacioDto create(EspacioRequestDto request);
    
    //Consultar un espacio activo por su identificador
    EspacioDto getById(Long id);
    
    //Listar todos los espacios activos
    List<EspacioDto> getAll();
    
    //Modificar los datos de un espacio activo
    EspacioDto update(Long id, EspacioRequestDto request);
    
    //Desactivar el registro cambiando su estatus a 0.
    void delete(Long id);
    
    //Listar activos cuyo estado permite reservas y cuyos catálogos están activos.
    List<EspacioDto> getDisponibles();
    
    // Buscar por nombre parcial, tipo por nombre o por identificador.
    List<EspacioDto> buscar(String nombre, String tipo, Long idTipo, Integer estatus);

    // Consultar activos (1) o inactivos (0).
    List<EspacioDto> getByEstatus(Integer estatus);

    //subirfoto
    EspacioDto subirFoto(Long id, MultipartFile archivo);
    
    //verfotografia
    Resource obtenerFoto(Long id);

}