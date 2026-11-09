package itch.lopez.espacios;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;
import itch.lopez.espacios.dto.*;
import itch.lopez.espacios.repository.*;
import itch.lopez.espacios.service.*;
import jakarta.validation.Validator;

@SpringBootTest
@ActiveProfiles("test")
class EspaciosIntegracionTests {
    @TempDir static Path fotos;
    @DynamicPropertySource
    static void configurar(DynamicPropertyRegistry registry) {
        registry.add("espacios.fotos.directorio", () -> fotos.toString());
    }
    @Autowired EspacioService espacios;
    @Autowired TipoEspacioService tipos;
    @Autowired EstadoEspacioService estados;
    @Autowired EspacioRepository espacioRepository;
    @Autowired TipoEspacioRepository tipoRepository;
    @Autowired EstadoEspacioRepository estadoRepository;
    @Autowired Validator validator;
    private Long tipo, estado;

    @BeforeEach
    void preparar() {
        espacioRepository.deleteAll();
        tipoRepository.deleteAll();
        estadoRepository.deleteAll();
        tipo = tipos.create(tipo("Sala flexible")).getId();
        estado = estados.create(estado("Habilitado para eventos", true)).getId();
    }

    private TipoEspacioRequestDto tipo(String nombre) {
        var r = new TipoEspacioRequestDto(); r.setNombre(nombre); return r;
    }
    private EstadoEspacioRequestDto estado(String nombre, boolean permite) {
        var r = new EstadoEspacioRequestDto(); r.setNombre(nombre);
        r.setPermiteReservas(permite); return r;
    }
    private EspacioRequestDto espacio(String nombre, String ubicacion) {
        var r = new EspacioRequestDto(); r.setNombre(nombre); r.setIdTipo(tipo);
        r.setIdEstado(estado); r.setCapacidad(100); r.setEsAlAireLibre(false);
        r.setUbicacionFisica(ubicacion); return r;
    }

    @Test void aceptaCatalogosNuevosYRelacionaPorId() {
        var e = espacios.create(espacio("Salón nuevo", "Edificio B"));
        assertEquals(tipo, e.getIdTipo());
        assertEquals("Sala flexible", e.getTipo());
        assertEquals("Habilitado para eventos", e.getEstado());
        assertEquals(1, espacios.getDisponibles().size());
    }

    @Test void buscaPorNombrePorTipoYCombinadosSinMayusculas() {
        espacios.create(espacio("Auditorio norte", "A"));
        espacios.create(espacio("Sala de lectura", "B"));
        var otro = tipos.create(tipo("Terraza")).getId();
        var r = espacio("Auditorio abierto", "C"); r.setIdTipo(otro); espacios.create(r);
        assertEquals(2, espacios.buscar("AUDITORIO", null, null, 1).size());
        assertEquals(2, espacios.buscar(null, "sala FLEXIBLE", null, 1).size());
        assertEquals(1, espacios.buscar("auditorio", "Sala flexible", null, 1).size());
        assertEquals(1, espacios.buscar("auditorio", null, otro, 1).size());
        assertTrue(espacios.buscar("lectura", "Terraza", null, 1).isEmpty());
    }

    @Test void losComodinesDelUsuarioSonTextoLiteral() {
        espacios.create(espacio("Sala 100%_nueva!", "A"));
        espacios.create(espacio("Sala comun", "B"));
        assertEquals(1, espacios.buscar("%_", null, null, 1).size());
        assertEquals(1, espacios.buscar("!", null, null, 1).size());
    }

    @Test void buscaPorEstatusYRechazaValoresDistintosDeCeroYUno() {
        var e = espacios.create(espacio("Sala", "A")); espacios.delete(e.getId());
        assertTrue(espacios.getAll().isEmpty());
        assertEquals(1, espacios.getByEstatus(0).size());
        assertEquals(1, espacios.buscar("Sala", null, null, 0).size());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> espacios.getByEstatus(2)).getStatusCode().value());
    }

    @Test void bajaLogicaYReactivacionConservanIdYFoto() {
        var r = espacio("Sala", "A"); var e = espacios.create(r);
        var entidad = espacioRepository.findById(e.getId()).orElseThrow();
        entidad.setFotoLugar("foto-existente.jpg"); espacioRepository.save(entidad);
        espacios.delete(e.getId());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> espacios.getById(e.getId())).getStatusCode().value());
        var reactivado = espacios.create(r);
        assertEquals(e.getId(), reactivado.getId());
        assertEquals("foto-existente.jpg", reactivado.getFotoLugar());
    }

    @Test void duplicadosYActualizacionRespetanNombreMasUbicacion() {
        var r = espacio("Sala", "A"); var e = espacios.create(r);
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> espacios.create(r)).getStatusCode().value());
        assertEquals(e.getId(), espacios.update(e.getId(), r).getId());
        var otro = espacios.create(espacio("Sala", "B"));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> espacios.update(otro.getId(), r)).getStatusCode().value());
    }

    @Test void disponibilidadDependeDelEstadoCreadoPorElUsuario() {
        espacios.create(espacio("Sala", "A"));
        assertEquals(1, espacios.getDisponibles().size());
        estados.update(estado, estado("Cerrado temporalmente", false));
        assertTrue(espacios.getDisponibles().isEmpty());
        estados.update(estado, estado("Listo para utilizar", true));
        assertEquals(1, espacios.getDisponibles().size());
    }

    @Test void noPermiteCatalogosInexistentesInactivosONombresDuplicados() {
        var r = espacio("Sala", "A"); r.setIdTipo(99999L);
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> espacios.create(r)).getStatusCode().value());
        tipos.delete(tipo); r.setIdTipo(tipo);
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> espacios.create(r)).getStatusCode().value());
        assertEquals(tipo, tipos.create(tipo("sala flexible")).getId());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> tipos.create(tipo("SALA FLEXIBLE"))).getStatusCode().value());
    }

    @Test void protejeCatalogosEnUsoYPermiteBajaSiNoHayEspaciosActivos() {
        var e = espacios.create(espacio("Sala", "A"));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> tipos.delete(tipo)).getStatusCode().value());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> estados.delete(estado)).getStatusCode().value());
        espacios.delete(e.getId()); tipos.delete(tipo); estados.delete(estado);
        assertEquals(1, tipos.getAll(0).size()); assertEquals(1, estados.getAll(0).size());
    }

    @Test void validaNombreCapacidadIdentificadoresYEstadoConfigurable() {
        var r = espacio("", "A"); r.setCapacidad(0); r.setIdTipo(null);
        assertEquals(3, validator.validate(r).size());
        assertFalse(validator.validate(estado("", true)).isEmpty());
    }

    @Test void reemplazaFotoYEliminaLaAnteriorDespuesDeGuardar() throws Exception {
        var e = espacios.create(espacio("Sala", "A"));
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB), "png", bytes);
        var archivo = new MockMultipartFile("archivo", "foto.png", "image/png", bytes.toByteArray());
        var primera = espacios.subirFoto(e.getId(), archivo);
        assertTrue(Files.exists(fotos.resolve(primera.getFotoLugar())));
        var segunda = espacios.subirFoto(e.getId(), archivo);
        assertFalse(Files.exists(fotos.resolve(primera.getFotoLugar())));
        assertTrue(Files.exists(fotos.resolve(segunda.getFotoLugar())));
        assertTrue(espacios.obtenerFoto(e.getId()).isReadable());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> espacios.subirFoto(e.getId(), null)).getStatusCode().value());
        assertEquals(415, assertThrows(ResponseStatusException.class,
                () -> espacios.subirFoto(e.getId(), new MockMultipartFile(
                        "archivo", "prueba.txt", "text/plain", new byte[]{1}))).getStatusCode().value());
    }
}
