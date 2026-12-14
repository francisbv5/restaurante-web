package pe.restaurante;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.restaurante.dao.PlatoDao;
import pe.restaurante.model.Plato;
import pe.restaurante.service.PlatoService;

/**
 * Pruebas unitarias de las reglas del menu. El DAO se simula con Mockito
 * para probar el servicio sin base de datos.
 */
class PlatoServiceTest {
    private final PlatoDao dao = mock(PlatoDao.class);
    private final PlatoService servicio = new PlatoService(dao);

    @Test
    @DisplayName("CP01: registra un plato valido")
    void registraPlatoValido() {
        servicio.registrar(" P01 ", "Pollo a la brasa", "25");

        verify(dao).insertar(new Plato("P01", "Pollo a la brasa", new BigDecimal("25.00")));
    }

    @ParameterizedTest(name = "CP02: rechaza el precio \"{0}\"")
    @ValueSource(strings = {"0", "-1", "abc", "", "10000"})
    void rechazaPrecioInvalido(String precio) {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("P01", "Pollo", precio));
        verify(dao, never()).insertar(any());
    }

    @Test
    @DisplayName("CP03: rechaza un codigo repetido")
    void rechazaCodigoRepetido() {
        when(dao.existe("P01")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("P01", "Pollo", "25"));
        verify(dao, never()).insertar(any());
    }

    @Test
    @DisplayName("CP04: rechaza un nombre vacio")
    void rechazaNombreVacio() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("P01", "   ", "25"));
    }

    @Test
    @DisplayName("CP05: no actualiza ni retira un plato que no existe")
    void rechazaPlatoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizar("X", "Jugo", "8"));
        assertThrows(IllegalArgumentException.class, () -> servicio.retirar("X"));
    }
}
