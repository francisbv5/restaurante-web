package pe.restaurante.model;

import java.math.BigDecimal;

/** Un plato del menu. El precio incluye IGV. */
public record Plato(String codigo, String nombre, BigDecimal precio) {
}
