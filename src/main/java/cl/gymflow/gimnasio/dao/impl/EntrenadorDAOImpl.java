package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.dao.EntrenadorDAO;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Entrenador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de entrenadores.
 */
public class EntrenadorDAOImpl implements EntrenadorDAO {

    private static final String SELECT_BASE = """
            SELECT id_entrenador, rut, nombres, apellidos, especialidad, email, telefono
            FROM entrenadores
            """;

    @Override
    public List<Entrenador> listar() {
        String sql = SELECT_BASE + " ORDER BY apellidos, nombres";
        List<Entrenador> entrenadores = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                entrenadores.add(mapear(rs));
            }
            return entrenadores;
        } catch (SQLException e) {
            throw traducir(e, "listar los entrenadores");
        }
    }

    @Override
    public Optional<Entrenador> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE id_entrenador = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar el entrenador");
        }
    }

    @Override
    public Optional<Entrenador> buscarPorRut(String rut) {
        String sql = SELECT_BASE + " WHERE rut = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar el entrenador por RUT");
        }
    }

    @Override
    public Entrenador insertar(Entrenador entrenador) {
        String sql = """
                INSERT INTO entrenadores (rut, nombres, apellidos, especialidad, email, telefono)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, entrenador.getRut());
            sentencia.setString(2, entrenador.getNombres());
            sentencia.setString(3, entrenador.getApellidos());
            sentencia.setString(4, entrenador.getEspecialidad());
            sentencia.setString(5, entrenador.getEmail());
            sentencia.setString(6, entrenador.getTelefono());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el entrenador.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    entrenador.setId(claves.getInt(1));
                }
            }
            return entrenador;
        } catch (SQLException e) {
            throw traducir(e, "registrar el entrenador");
        }
    }

    @Override
    public boolean actualizar(Entrenador entrenador) {
        String sql = """
                UPDATE entrenadores
                   SET rut = ?, nombres = ?, apellidos = ?, especialidad = ?, email = ?, telefono = ?
                 WHERE id_entrenador = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, entrenador.getRut());
            sentencia.setString(2, entrenador.getNombres());
            sentencia.setString(3, entrenador.getApellidos());
            sentencia.setString(4, entrenador.getEspecialidad());
            sentencia.setString(5, entrenador.getEmail());
            sentencia.setString(6, entrenador.getTelefono());
            sentencia.setInt(7, entrenador.getId());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "actualizar el entrenador");
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM entrenadores WHERE id_entrenador = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "eliminar el entrenador");
        }
    }

    private Entrenador mapear(ResultSet rs) throws SQLException {
        return new Entrenador(
                rs.getInt("id_entrenador"),
                rs.getString("rut"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("email"),
                rs.getString("telefono"),
                rs.getString("especialidad")
        );
    }

    private PersistenciaException traducir(SQLException e, String accion) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            return new PersistenciaException(
                    "No se pudo " + accion + ": el RUT ya está registrado o los datos violan una restricción.",
                    e);
        }
        return new PersistenciaException(
                "Error al " + accion + " en la base de datos: " + e.getMessage(), e);
    }
}
