package pe.restaurante.web;

import java.util.List;
import pe.restaurante.model.Plato;

/** Genera el HTML de la pantalla del menu. */
final class Pagina {
    private Pagina() {
    }

    static String menu(List<Plato> platos, String mensaje, boolean error) {
        StringBuilder filas = new StringBuilder();
        for (Plato p : platos) {
            filas.append("<tr><td>").append(escapar(p.codigo()))
                    .append("</td><td>").append(escapar(p.nombre()))
                    .append("</td><td class=\"num\">S/ ").append(p.precio().toPlainString())
                    .append("</td><td><form method=\"post\" action=\"/retirar\">")
                    .append("<input type=\"hidden\" name=\"codigo\" value=\"").append(escapar(p.codigo()))
                    .append("\"><button class=\"sec\">Retirar</button></form></td></tr>");
        }
        if (platos.isEmpty()) {
            filas.append("<tr><td colspan=\"4\">Todavía no hay platos</td></tr>");
        }
        String aviso = mensaje.isEmpty() ? ""
                : "<p class=\"" + (error ? "error" : "ok") + "\">" + escapar(mensaje) + "</p>";
        return """
                <!DOCTYPE html>
                <html lang="es"><head><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Menú de platos</title>
                <style>
                body{font-family:system-ui,sans-serif;max-width:720px;margin:2rem auto;padding:0 1rem;color:#222}
                input{padding:.5rem;margin:0 .5rem .5rem 0;border:1px solid #999;border-radius:4px}
                button{padding:.5rem .9rem;border:0;border-radius:4px;background:#1d5c96;color:#fff;cursor:pointer}
                button.sec{background:#666}
                table{width:100%%;border-collapse:collapse;margin-top:1rem}
                th,td{border-bottom:1px solid #ddd;padding:.5rem;text-align:left}
                td.num{text-align:right}
                .ok{background:#e4f4e4;padding:.6rem}.error{background:#fbe5e5;padding:.6rem}
                </style></head><body>
                <h1>Restaurante: menú de platos</h1>
                %s
                <form method="post" action="/guardar">
                <input name="codigo" placeholder="Código" maxlength="10" required>
                <input name="nombre" placeholder="Nombre" maxlength="60" required>
                <input name="precio" placeholder="Precio" inputmode="decimal" required>
                <button name="accion" value="registrar">Registrar</button>
                <button name="accion" value="actualizar">Actualizar</button>
                </form>
                <table><tr><th>Código</th><th>Plato</th><th>Precio</th><th></th></tr>%s</table>
                </body></html>
                """.formatted(aviso, filas);
    }

    static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
