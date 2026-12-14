package pe.restaurante.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import pe.restaurante.service.PlatoService;

/** Controlador web: recibe las peticiones y llama al servicio. */
public class ServidorWeb {
    private static final int MAX_CUERPO = 4096;

    private final PlatoService servicio;
    private final HttpServer servidor;

    public ServidorWeb(PlatoService servicio, int puerto) throws IOException {
        this.servicio = servicio;
        this.servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        servidor.createContext("/", this::atender);
    }

    public void iniciar() {
        servidor.start();
    }

    public void detener() {
        servidor.stop(0);
    }

    public int puerto() {
        return servidor.getAddress().getPort();
    }

    private void atender(HttpExchange peticion) throws IOException {
        String ruta = peticion.getRequestURI().getPath();
        String metodo = peticion.getRequestMethod();
        try {
            if ("GET".equals(metodo) && "/".equals(ruta)) {
                responder(peticion, 200, "", false);
            } else if ("POST".equals(metodo) && "/guardar".equals(ruta)) {
                guardar(peticion, leer(peticion));
            } else if ("POST".equals(metodo) && "/retirar".equals(ruta)) {
                servicio.retirar(leer(peticion).get("codigo"));
                responder(peticion, 200, "Plato retirado", false);
            } else {
                responder(peticion, 404, "Pagina no encontrada", true);
            }
        } catch (IllegalArgumentException e) {
            responder(peticion, 400, e.getMessage(), true);
        } finally {
            peticion.close();
        }
    }

    private void guardar(HttpExchange peticion, Map<String, String> datos) throws IOException {
        if ("actualizar".equals(datos.get("accion"))) {
            servicio.actualizar(datos.get("codigo"), datos.get("nombre"), datos.get("precio"));
            responder(peticion, 200, "Plato actualizado", false);
        } else {
            servicio.registrar(datos.get("codigo"), datos.get("nombre"), datos.get("precio"));
            responder(peticion, 200, "Plato registrado", false);
        }
    }

    private static Map<String, String> leer(HttpExchange peticion) throws IOException {
        String cuerpo = new String(peticion.getRequestBody().readNBytes(MAX_CUERPO), StandardCharsets.UTF_8);
        Map<String, String> datos = new HashMap<>();
        for (String par : cuerpo.split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length == 2) {
                datos.put(partes[0], URLDecoder.decode(partes[1], StandardCharsets.UTF_8));
            }
        }
        return datos;
    }

    private void responder(HttpExchange peticion, int estado, String mensaje, boolean error) throws IOException {
        byte[] html = Pagina.menu(servicio.listar(), mensaje, error).getBytes(StandardCharsets.UTF_8);
        peticion.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        peticion.sendResponseHeaders(estado, html.length);
        try (OutputStream salida = peticion.getResponseBody()) {
            salida.write(html);
        }
    }
}
