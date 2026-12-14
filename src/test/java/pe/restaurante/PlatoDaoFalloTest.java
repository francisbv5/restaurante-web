package pe.restaurante;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.restaurante.dao.PersistenciaException;
import pe.restaurante.dao.PlatoDaoSql;
import pe.restaurante.model.Plato;

/** Comprueba que un fallo de la base de datos se informa con una excepcion propia. */
class PlatoDaoFalloTest {
    @Test
    @DisplayName("CP10: si la tabla no esta disponible, cada operacion lanza PersistenciaException")
    void informaFalloDeBaseDeDatos() {
        // Una base H2 en memoria sin DB_CLOSE_DELAY se borra al cerrar la conexion.
        PlatoDaoSql dao = new PlatoDaoSql("jdbc:h2:mem:sin-tabla");
        Plato plato = new Plato("P01", "Pollo", BigDecimal.TEN);

        assertThrows(PersistenciaException.class, dao::listarDisponibles);
        assertThrows(PersistenciaException.class, () -> dao.existe("P01"));
        assertThrows(PersistenciaException.class, () -> dao.insertar(plato));
        assertThrows(PersistenciaException.class, () -> dao.retirar("P01"));
    }
}
