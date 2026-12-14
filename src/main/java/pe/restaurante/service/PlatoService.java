package pe.restaurante.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import pe.restaurante.dao.PlatoDao;
import pe.restaurante.model.Plato;

/** Reglas de negocio del menu. */
public class PlatoService {
    private static final int MAX_CODIGO = 10;
    private static final int MAX_NOMBRE = 60;
    private static final BigDecimal MAX_PRECIO = new BigDecimal("9999.99");

    private final PlatoDao dao;

    public PlatoService(PlatoDao dao) {
        this.dao = dao;
    }

    public List<Plato> listar() {
        return dao.listarDisponibles();
    }

    public void registrar(String codigo, String nombre, String precio) {
        Plato plato = crear(codigo, nombre, precio);
        if (dao.existe(plato.codigo())) {
            throw new IllegalArgumentException("Ya existe un plato con ese código");
        }
        dao.insertar(plato);
    }

    public void actualizar(String codigo, String nombre, String precio) {
        if (!dao.actualizar(crear(codigo, nombre, precio))) {
            throw new IllegalArgumentException("No existe un plato disponible con ese código");
        }
    }

    public void retirar(String codigo) {
        if (!dao.retirar(texto(codigo, "código", MAX_CODIGO))) {
            throw new IllegalArgumentException("No existe un plato disponible con ese código");
        }
    }

    private Plato crear(String codigo, String nombre, String precio) {
        return new Plato(texto(codigo, "código", MAX_CODIGO), texto(nombre, "nombre", MAX_NOMBRE), importe(precio));
    }

    private static String texto(String valor, String campo, int maximo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty() || limpio.length() > maximo) {
            throw new IllegalArgumentException("El " + campo + " debe tener entre 1 y " + maximo + " caracteres");
        }
        return limpio;
    }

    private static BigDecimal importe(String valor) {
        BigDecimal precio;
        try {
            precio = new BigDecimal(valor == null ? "" : valor.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException("El precio debe ser un número", e);
        }
        if (precio.signum() <= 0 || precio.compareTo(MAX_PRECIO) > 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0 y como máximo " + MAX_PRECIO);
        }
        return precio;
    }
}
