package pe.restaurante;

import java.io.IOException;
import pe.restaurante.dao.PlatoDaoSql;
import pe.restaurante.service.PlatoService;
import pe.restaurante.web.ServidorWeb;

public final class Aplicacion {
    private Aplicacion() {
    }

    public static void main(String[] args) throws IOException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:h2:file:./data/restaurante");
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        ServidorWeb web = new ServidorWeb(new PlatoService(new PlatoDaoSql(url)), puerto);
        web.iniciar();
        System.out.println("Aplicacion lista en http://localhost:" + puerto);
    }
}
