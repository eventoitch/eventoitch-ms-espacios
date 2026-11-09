package itch.lopez.espacios.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import itch.lopez.espacios.dto.EspacioDto;
import itch.lopez.espacios.dto.EspacioRequestDto;
import itch.lopez.espacios.model.EstadoEspacio;
import itch.lopez.espacios.model.TipoEspacio;
import itch.lopez.espacios.repository.EstadoEspacioRepository;
import itch.lopez.espacios.repository.TipoEspacioRepository;
import java.util.Locale;
import itch.lopez.espacios.mapper.EspacioMapper;
import itch.lopez.espacios.model.Espacio;
import itch.lopez.espacios.repository.EspacioRepository;
import itch.lopez.espacios.service.EspacioService;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EspacioServiceImpl implements EspacioService {

    private final EspacioRepository espacioRepository;
    private final TipoEspacioRepository tipoRepository;
    private final EstadoEspacioRepository estadoRepository;
    
    @Value("${espacios.fotos.directorio}")
    private String directorioFotos;
    
    //Registrar un espacio nuevo o reactivar
    @Override
    public EspacioDto create(EspacioRequestDto request) {

        Optional<Espacio> existente = espacioRepository
                .findByNombreIgnoreCaseAndUbicacionFisicaIgnoreCase(
                        request.getNombre().trim(),
                        request.getUbicacionFisica().trim());

        Espacio espacio;

        if (existente.isPresent()) {

            espacio = existente.get();

            if (espacio.getEstatus() == 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El espacio ya está registrado y activo");
            }

            actualizarDatos(espacio, request);
            espacio.setEstatus(1);

        } else {
            espacio = EspacioMapper.mapToEspacio(request,
                    buscarTipoActivo(request.getIdTipo()),
                    buscarEstadoActivo(request.getIdEstado()));
        }

        Espacio guardado = espacioRepository.save(espacio);

        return EspacioMapper.mapToEspacioDto(guardado);
    }
    
    //consultar un espacio específico
    @Override
    @Transactional(readOnly = true)
    public EspacioDto getById(Long id) {

        Espacio espacio = buscarActivo(id);
        

        return EspacioMapper.mapToEspacioDto(espacio);
    }
    //listar los espacios activos
    @Override
    @Transactional(readOnly = true)
    public List<EspacioDto> getAll() {

        return espacioRepository.findByEstatusOrderByIdAsc(1)
                .stream()
                .map(EspacioMapper::mapToEspacioDto)
                .toList();
    }
    //modificar un espacio
    @Override
    public EspacioDto update(Long id, EspacioRequestDto request) {

        Espacio espacio = buscarActivo(id);

        Optional<Espacio> repetido = espacioRepository
                .findByNombreIgnoreCaseAndUbicacionFisicaIgnoreCase(
                        request.getNombre().trim(),
                        request.getUbicacionFisica().trim());

        if (repetido.isPresent()
                && !repetido.get().getId().equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro espacio con ese nombre y ubicación");
        }

        actualizarDatos(espacio, request);

        Espacio actualizado = espacioRepository.save(espacio);

        return EspacioMapper.mapToEspacioDto(actualizado);
    }
    //desactivar un espacio
    @Override
    public void delete(Long id) {

        Espacio espacio = buscarActivo(id);

        espacio.setEstatus(0);

        espacioRepository.save(espacio);
    }
    //listar lugares habilitados
    @Override
    @Transactional(readOnly = true)
    public List<EspacioDto> getDisponibles() {

        return espacioRepository
                .buscarDisponibles()
                .stream()
                .map(EspacioMapper::mapToEspacioDto)
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public List<EspacioDto> buscar(String nombre, String tipo, Long idTipo, Integer estatus) {
        validarEstatus(estatus);
        if (idTipo != null && idTipo <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El identificador del tipo debe ser mayor que cero");
        }
        String patron = normalizarFiltro(nombre);
        if (patron != null) {
            patron = "%" + patron.replace("!", "!!").replace("%", "!%")
                    .replace("_", "!_") + "%";
        }
        return espacioRepository.buscar(patron, normalizarFiltro(tipo), idTipo, estatus)
                .stream().map(EspacioMapper::mapToEspacioDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EspacioDto> getByEstatus(Integer estatus) {
        validarEstatus(estatus);
        return espacioRepository.findByEstatusOrderByIdAsc(estatus).stream()
                .map(EspacioMapper::mapToEspacioDto).toList();
    }

    private String normalizarFiltro(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim().toLowerCase(Locale.ROOT);
    }

    private void validarEstatus(Integer estatus) {
        if (estatus == null || (estatus != 0 && estatus != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estatus debe ser 0 (inactivo) o 1 (activo)");
        }
    }

    private TipoEspacio buscarTipoActivo(Long id) {
        return tipoRepository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró un tipo de espacio activo con id " + id));
    }

    private EstadoEspacio buscarEstadoActivo(Long id) {
        return estadoRepository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró un estado del espacio activo con id " + id));
    }

    //ayuda a encontrar un registro
    private Espacio buscarActivo(Long id) {

        return espacioRepository.findByIdAndEstatus(id, 1)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró un espacio activo con id " + id));
    }
    //copiar los campos editables
    private void actualizarDatos(
            Espacio espacio,
            EspacioRequestDto request) {

        espacio.setNombre(request.getNombre().trim());
        espacio.setTipo(buscarTipoActivo(request.getIdTipo()));
        espacio.setCapacidad(request.getCapacidad());
        espacio.setEsAlAireLibre(request.getEsAlAireLibre());
        espacio.setUbicacionFisica(
                request.getUbicacionFisica().trim());
        espacio.setEstado(buscarEstadoActivo(request.getIdEstado()));
    }
    //subirImagen
    @Override
    public EspacioDto subirFoto(Long id, MultipartFile archivo) {

        Espacio espacio = buscarActivo(id);
        String fotoAnterior = espacio.getFotoLugar();

        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar una imagen");
        }

        String extension;

        if ("image/jpeg".equals(archivo.getContentType())) {
            extension = ".jpg";
        } else if ("image/png".equals(archivo.getContentType())) {
            extension = ".png";
        } else {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Solo se permiten imágenes JPG o PNG");
        }

        try (InputStream entrada = archivo.getInputStream()) {

            if (ImageIO.read(entrada) == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El archivo no contiene una imagen válida");
            }

        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pudo leer la imagen",
                    ex);
        }

        String nombreArchivo = UUID.randomUUID() + extension;

        Path directorio = Path.of(directorioFotos)
                .toAbsolutePath()
                .normalize();

        Path destino = directorio.resolve(nombreArchivo);

        try {

            Files.createDirectories(directorio);

            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, destino);
            }

        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la imagen",
                    ex);
        }

        espacio.setFotoLugar(nombreArchivo);
        
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int resultado) {

                        if (resultado == TransactionSynchronization.STATUS_COMMITTED) {

                            if (fotoAnterior != null && !fotoAnterior.isBlank()) {

                                Path anterior = directorio.resolve(fotoAnterior)
                                        .normalize();

                                if (anterior.startsWith(directorio)
                                        && !anterior.equals(destino)) {

                                    eliminarArchivo(anterior);
                                }
                            }

                        } else if (resultado
                                == TransactionSynchronization.STATUS_ROLLED_BACK) {

                            eliminarArchivo(destino);
                        }
                    }
                });
        

        Espacio guardado = espacioRepository.save(espacio);

        return EspacioMapper.mapToEspacioDto(guardado);
        
        
    }
    //eliminarimg
    private void eliminarArchivo(Path archivo) {

        try {

            Files.deleteIfExists(archivo);

        } catch (IOException ex) {

            log.warn("No se pudo eliminar el archivo {}", archivo, ex);
        }
    }
    
    //verimg
    @Override
    @Transactional(readOnly = true)
    public Resource obtenerFoto(Long id) {

        Espacio espacio = buscarActivo(id);

        if (espacio.getFotoLugar() == null
                || espacio.getFotoLugar().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El espacio no tiene una fotografía registrada");
        }

        Path directorio = Path.of(directorioFotos)
                .toAbsolutePath()
                .normalize();

        Path ruta = directorio.resolve(espacio.getFotoLugar())
                .normalize();

        if (!ruta.startsWith(directorio)
                || !Files.isRegularFile(ruta)
                || !Files.isReadable(ruta)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró el archivo de la fotografía");
        }

        return new FileSystemResource(ruta);
    }

}