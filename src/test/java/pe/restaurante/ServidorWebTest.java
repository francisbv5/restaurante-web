package pe.restaurante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.restaurante.dao.PlatoDaoSql;
import pe.restaurante.service.PlatoService;
import pe.restaurante.web.ServidorWeb;

/** Pruebas de integracion: servidor web, servicio y base de datos H2 en memoria. */
class ServidorWebTest {
    private final HttpClient cliente = HttpClient.newHttpClient();
    private ServidorWeb web;

    @BeforeEach
    void iniciar() throws IOException {
        String url = "jdbc:h2:mem:t" + System.nanoTime() + ";DB_CLOSE_DELAY=-1";
        web = new ServidorWeb(new PlatoService(new PlatoDaoSql(url)), 0);
        web.iniciar();
    }

    @AfterEach
    void detener() {
        web.detener();
    }

    private HttpResponse<String> enviar(String ruta, String cuerpo) throws IOException, InterruptedException {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + web.puerto() + ruta));
        if (cuerpo != null) {
            peticion.POST(HttpRequest.BodyPublishers.ofString(cuerpo));
        }
        return cliente.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("CP06: registrar, actualizar y retirar un plato")
    void cicloCompleto() throws Exception {
        assertTrue(enviar("/", null).body().contains("Todavía no hay platos"));

        assertEquals(200, enviar("/guardar", "codigo=P01&nombre=Pollo&precio=25&accion=registrar").statusCode());
        assertTrue(enviar("/", null).body().contains("S/ 25.00"));

        assertEquals(200, enviar("/guardar", "codigo=P01&nombre=Pollo&precio=27.5&accion=actualizar").statusCode());
        assertTrue(enviar("/", null).body().contains("S/ 27.50"));

        assertEquals(200, enviar("/retirar", "codigo=P01").statusCode());
        assertTrue(enviar("/", null).body().contains("Todavía no hay platos"));
    }

    @Test
    @DisplayName("CP07: un precio invalido responde 400")
    void precioInvalido() throws Exception {
        assertEquals(400, enviar("/guardar", "codigo=P01&nombre=Pollo&precio=0").statusCode());
    }

    @Test
    @DisplayName("CP08: el texto del usuario no se interpreta como HTML")
    void escapaHtml() throws Exception {
        String pagina = enviar("/guardar", "codigo=P02&nombre=%3Cscript%3E&precio=5").body();

        assertFalse(pagina.contains("<script>"));
        assertTrue(pagina.contains("&lt;script&gt;"));
    }

    @Test
    @DisplayName("CP09: una ruta desconocida responde 404")
    void rutaDesconocida() throws Exception {
        assertEquals(404, enviar("/otra", null).statusCode());
    }
}
