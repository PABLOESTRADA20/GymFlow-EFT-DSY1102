package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.dao.SocioDAO;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de socios.
 */
public class SocioDAOImpl implements SocioDAO {

    private static final String SELECT_BASE = """
            SELECT %s
            FROM socios s
            INNER JOIN membresias m ON m.id_membresia = s.id_membresia
            """.formatted(SocioMapper.COLUMNAS);

    @Override
    public List<Socio> listar() {
        String sql = SELECT_BASE + " ORDER BY s.apellidos, s.nombres";
        List<Socio> socios = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                socios.add(SocioMapper.mapear(rs));
            }
            return socios;
        } catch (SQLException e) {
            throw traducir(e, "listar los socios");
        }
    }

    @Override
    public Optional<Socio> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE s.id_socio = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(SocioMapper.mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar el socio");
        }
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) {
        String sql = SELECT_BASE + " WHERE s.rut = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(SocioMapper.mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar el socio por RUT");
        }
    }

    @Override
    public Socio insertar(Socio socio) {
        String sql = """
                INSERT INTO socios
                    (rut, nombres, apellidos, email, telefono, fecha_nacimiento,
                     id_membresia, fecha_inicio, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, socio.getRut());
            sentencia.setString(2, socio.getNombres());
            sentencia.setString(3, socio.getApellidos());
            sentencia.setString(4, socio.getEmail());
            sentencia.setString(5, socio.getTelefono());
            setFecha(sentencia, 6, socio.getFechaNacimiento());
            sentencia.setInt(7, socio.getMembresia().getId());
            sentencia.setDate(8, Date.valueOf(socio.getFechaInicio()));
            sentencia.setString(9, socio.getEstado().name());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el socio.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    socio.setId(claves.getInt(1));
                }
            }
            return socio;
        } catch (SQLException e) {
            throw traducir(e, "registrar el socio");
        }
    }

    @Override
    public boolean actualizar(Socio socio) {
        String sql = """
                UPDATE socios
                   SET rut = ?, nombres = ?, apellidos = ?, email = ?, telefono = ?,
                       fecha_nacimiento = ?, id_membresia = ?, fecha_inicio = ?, estado = ?
                 WHERE id_socio = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, socio.getRut());
            sentencia.setString(2, socio.getNombres());
            sentencia.setString(3, socio.getApellidos());
            sentencia.setString(4, socio.getEmail());
            sentencia.setString(5, socio.getTelefono());
            setFecha(sentencia, 6, socio.getFechaNacimiento());
            sentencia.setInt(7, socio.getMembresia().getId());
            sentencia.setDate(8, Date.valueOf(socio.getFechaInicio()));
            sentencia.setString(9, socio.getEstado().name());
            sentencia.setInt(10, socio.getId());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "actualizar el socio");
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM socios WHERE id_socio = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "eliminar el socio");
        }
    }

    private void setFecha(PreparedStatement sentencia, int indice, java.time.LocalDate fecha)
            throws SQLException {
        if (fecha == null) {
            sentencia.setNull(indice, Types.DATE);
        } else {
            sentencia.setDate(indice, Date.valueOf(fecha));
        }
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
