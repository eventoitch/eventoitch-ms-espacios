package itch.lopez.espacios;

import static org.junit.jupiter.api.Assertions.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:espacioshttp;MODE=MySQL;DB_CLOSE_DELAY=-1")
class EspaciosHttpTests {
    @Autowired Environment environment;
    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> enviar(String metodo, String ruta, String json) throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:"
                + environment.getRequiredProperty("local.server.port") + ruta));
        b.header("Content-Type", "application/json");
        b.header("Authorization", Tokens.bearer("ADMINISTRADOR", 1));
        b.method(metodo, json == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json));
        return cliente.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }
    private long id(HttpResponse<String> respuesta) {
        var m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(respuesta.body());
        assertTrue(m.find(), respuesta.body()); return Long.parseLong(m.group(1));
    }

    @Test void flujoHttpCompletoConCatalogosConsultasYErrores() throws Exception {
        var t = enviar("POST", "/api/tipos-espacio", "{\"nombre\":\"Taller digital HTTP\"}");
        assertEquals(201, t.statusCode(), t.body()); long idTipo = id(t);
        var s = enviar("POST", "/api/estados-espacio",
                "{\"nombre\":\"Habilitado por el usuario HTTP\",\"permiteReservas\":true}");
        assertEquals(201, s.statusCode(), s.body()); long idEstado = id(s);
        String datos = """
                {"nombre":"Sala HTTP norte","idTipo":%d,"capacidad":50,
                 "esAlAireLibre":false,"ubicacionFisica":"Edificio HTTP","idEstado":%d}
                """.formatted(idTipo, idEstado);
        var e = enviar("POST", "/api/espacios", datos);
        assertEquals(201, e.statusCode(), e.body()); long idEspacio = id(e);
        assertTrue(e.body().contains("Taller digital HTTP"));
        String tipo = URLEncoder.encode("taller DIGITAL http", StandardCharsets.UTF_8);
        var busqueda = enviar("GET", "/api/espacios/buscar?nombre=NORTE&tipo=" + tipo, null);
        assertEquals(200, busqueda.statusCode(), busqueda.body());
        assertTrue(busqueda.body().contains("Sala HTTP norte"));
        assertEquals(200, enviar("GET", "/api/espacios/buscar?idTipo=" + idTipo, null).statusCode());
        assertEquals(200, enviar("GET", "/api/espacios/estatus/1", null).statusCode());
        assertEquals(400, enviar("GET", "/api/espacios/estatus/2", null).statusCode());
        assertEquals(400, enviar("GET", "/api/espacios/estatus/texto", null).statusCode());
        var invalido = enviar("POST", "/api/espacios", "{}");
        assertEquals(400, invalido.statusCode()); assertTrue(invalido.body().contains("errores"));
        assertEquals(404, enviar("GET", "/api/espacios/999999", null).statusCode());
        assertEquals(409, enviar("POST", "/api/espacios", datos).statusCode());
        assertEquals(409, enviar("DELETE", "/api/tipos-espacio/" + idTipo, null).statusCode());
        assertEquals(200, enviar("PUT", "/api/espacios/" + idEspacio, datos).statusCode());
        assertEquals(200, enviar("DELETE", "/api/espacios/" + idEspacio, null).statusCode());
        assertTrue(enviar("GET", "/api/espacios/estatus/0", null).body().contains("Sala HTTP norte"));
        assertEquals(404, enviar("GET", "/api/espacios/" + idEspacio, null).statusCode());
        assertEquals(idEspacio, id(enviar("POST", "/api/espacios", datos)));

        String boundary = "EspaciosBoundaryPrueba";
        String cabecera = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"archivo\"; filename=\"prueba.txt\"\r\nContent-Type: text/plain\r\n\r\n";
        String cierre = "\r\n--" + boundary + "--\r\n";
        var uri = URI.create("http://localhost:" + environment.getRequiredProperty("local.server.port")
                + "/api/espacios/" + idEspacio + "/foto");
        var pequeno = HttpRequest.newBuilder(uri).header("Authorization", Tokens.bearer("ADMINISTRADOR", 1)).header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofString(cabecera + "hola" + cierre)).build();
        var formato = cliente.send(pequeno, HttpResponse.BodyHandlers.ofString());
        assertEquals(415, formato.statusCode()); assertTrue(formato.body().contains("JPG o PNG"));
        var grande = HttpRequest.newBuilder(uri).header("Authorization", Tokens.bearer("ADMINISTRADOR", 1)).header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.concat(HttpRequest.BodyPublishers.ofString(cabecera),
                        HttpRequest.BodyPublishers.ofByteArray(new byte[5 * 1024 * 1024 + 100]),
                        HttpRequest.BodyPublishers.ofString(cierre))).build();
        var tamano = cliente.send(grande, HttpResponse.BodyHandlers.ofString());
        assertEquals(413, tamano.statusCode()); assertTrue(tamano.body().contains("5 MB"), tamano.body());
    }

    private int estado(String metodo, String ruta, String autorizacion) throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:"
                + environment.getRequiredProperty("local.server.port") + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, HttpRequest.BodyPublishers.ofString("{}"));
        if (autorizacion != null) b.header("Authorization", autorizacion);
        return cliente.send(b.build(), HttpResponse.BodyHandlers.ofString()).statusCode();
    }

    @Test void lecturaPublicaYEscriturasSoloAdministrador() throws Exception {
        assertEquals(200, estado("GET", "/api/espacios", null));
        assertEquals(200, estado("GET", "/api/espacios/disponibles", null));
        for (String base : new String[] {"/api/espacios", "/api/tipos-espacio", "/api/estados-espacio"}) {
            for (String[] escritura : new String[][] {{"POST", base}, {"PUT", base + "/1"}, {"DELETE", base + "/1"}}) {
                assertEquals(401, estado(escritura[0], escritura[1], null), escritura[1]);
                assertEquals(403, estado(escritura[0], escritura[1], Tokens.bearer("ORGANIZADOR", 2)), escritura[1]);
            }
        }
        assertEquals(403, estado("POST", "/api/espacios/1/foto", Tokens.bearer("ESTUDIANTE", 3)));
        assertEquals(401, estado("GET", "/api/tipos-espacio", null));
        assertEquals(200, estado("GET", "/api/tipos-espacio", Tokens.bearer("ESTUDIANTE", 3)));
    }
}
