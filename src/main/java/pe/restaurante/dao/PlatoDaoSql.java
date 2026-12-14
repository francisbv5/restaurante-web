package pe.restaurante.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import pe.restaurante.model.Plato;

/** Acceso a la base de datos con consultas preparadas. */
public class PlatoDaoSql implements PlatoDao {
    private final String url;

    public PlatoDaoSql(String url) {
        this.url = url;
        crearTabla();
    }

    private Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    private void crearTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS plato ("
                + "codigo VARCHAR(10) PRIMARY KEY,"
                + "nombre VARCHAR(60) NOT NULL,"
                + "precio DECIMAL(8,2) NOT NULL CHECK (precio > 0),"
                + "disponible BOOLEAN NOT NULL DEFAULT TRUE)";
        try (Connection cn = abrir(); Statement st = cn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo crear la tabla", e);
        }
    }

    @Override
    public List<Plato> listarDisponibles() {
        String sql = "SELECT codigo, nombre, precio FROM plato WHERE disponible ORDER BY codigo";
        try (Connection cn = abrir();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<Plato> platos = new ArrayList<>();
            while (rs.next()) {
                platos.add(new Plato(rs.getString(1), rs.getString(2), rs.getBigDecimal(3)));
            }
            return platos;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar el menu", e);
        }
    }

    @Override
    public boolean existe(String codigo) {
        try (Connection cn = abrir();
                PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM plato WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el plato", e);
        }
    }

    @Override
    public void insertar(Plato plato) {
        ejecutar("INSERT INTO plato (nombre, precio, codigo) VALUES (?, ?, ?)", plato);
    }

    @Override
    public boolean actualizar(Plato plato) {
        return ejecutar("UPDATE plato SET nombre = ?, precio = ? WHERE codigo = ? AND disponible", plato) == 1;
    }

    private int ejecutar(String sql, Plato plato) {
        try (Connection cn = abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, plato.nombre());
            ps.setBigDecimal(2, plato.precio());
            ps.setString(3, plato.codigo());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el plato", e);
        }
    }

    @Override
    public boolean retirar(String codigo) {
        String sql = "UPDATE plato SET disponible = FALSE WHERE codigo = ? AND disponible";
        try (Connection cn = abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo retirar el plato", e);
        }
    }
}
