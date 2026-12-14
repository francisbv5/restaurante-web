package pe.restaurante.dao;

import java.util.List;
import pe.restaurante.model.Plato;

public interface PlatoDao {
    List<Plato> listarDisponibles();

    boolean existe(String codigo);

    void insertar(Plato plato);

    boolean actualizar(Plato plato);

    boolean retirar(String codigo);
}
