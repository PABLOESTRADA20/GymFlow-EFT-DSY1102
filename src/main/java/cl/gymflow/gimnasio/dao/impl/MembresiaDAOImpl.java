package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.dao.MembresiaDAO;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MembresiaFactory;
import cl.gymflow.gimnasio.model.TipoMembresia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de membresías.
 */
public class MembresiaDAOImpl implements MembresiaDAO {

    private static final String SELECT_BASE = """
            SELECT id_membresia, tipo, nombre, precio_base, descripcion
            FROM membresias
            """;

    @Override
    public List<Membresia> listar() {
        String sql = SELECT_BASE + " ORDER BY tipo, nombre";
        List<Membresia> membresias = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                membresias.add(mapear(rs));
            }
            return membresias;
        } catch (SQLException e) {
            throw traducir(e, "listar las membresías");
        }
    }

    @Override
    public Optional<Membresia> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE id_membresia = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar la membresía");
        }
    }

    @Override
    public Membresia insertar(Membresia membresia) {
        String sql = """
                INSERT INTO membresias (tipo, nombre, precio_base, descripcion)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, membresia.getTipo().name());
            sentencia.setString(2, membresia.getNombre());
            sentencia.setDouble(3, membresia.getPrecioBase());
            sentencia.setString(4, membresia.getDescripcion());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar la membresía.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    membresia.setId(claves.getInt(1));
                }
            }
            return membresia;
        } catch (SQLException e) {
            throw traducir(e, "registrar la membresía");
        }
    }

    @Override
    public boolean actualizar(Membresia membresia) {
        String sql = """
                UPDATE membresias
                   SET tipo = ?, nombre = ?, precio_base = ?, descripcion = ?
                 WHERE id_membresia = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, membresia.getTipo().name());
            sentencia.setString(2, membresia.getNombre());
            sentencia.setDouble(3, membresia.getPrecioBase());
            sentencia.setString(4, membresia.getDescripcion());
            sentencia.setInt(5, membresia.getId());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "actualizar la membresía");
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM membresias WHERE id_membresia = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "eliminar la membresía");
        }
    }

    private Membresia mapear(ResultSet rs) throws SQLException {
        return MembresiaFactory.crear(
                rs.getInt("id_membresia"),
                TipoMembresia.valueOf(rs.getString("tipo")),
                rs.getString("nombre"),
                rs.getBigDecimal("precio_base").doubleValue(),
                rs.getString("descripcion")
        );
    }

    private PersistenciaException traducir(SQLException e, String accion) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            return new PersistenciaException(
                    "No se pudo " + accion + ": la membresía tiene socios asociados o los datos violan una restricción.",
                    e);
        }
        return new PersistenciaException(
                "Error al " + accion + " en la base de datos: " + e.getMessage(), e);
    }
}
