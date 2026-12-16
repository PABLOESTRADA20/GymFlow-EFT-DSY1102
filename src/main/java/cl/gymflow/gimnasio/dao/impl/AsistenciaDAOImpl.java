package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.dao.AsistenciaDAO;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Asistencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de asistencias.
 */
public class AsistenciaDAOImpl implements AsistenciaDAO {

    private static final String SELECT_BASE = """
            SELECT a.id_asistencia, a.fecha, a.hora_entrada,
                   %s
            FROM asistencias a
            INNER JOIN socios s ON s.id_socio = a.id_socio
            INNER JOIN membresias m ON m.id_membresia = s.id_membresia
            """.formatted(SocioMapper.COLUMNAS);

    @Override
    public List<Asistencia> listar() {
        String sql = SELECT_BASE + " ORDER BY a.fecha DESC, a.hora_entrada DESC";
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                asistencias.add(mapear(rs));
            }
            return asistencias;
        } catch (SQLException e) {
            throw traducir(e, "listar las asistencias");
        }
    }

    @Override
    public List<Asistencia> listarPorSocio(int idSocio) {
        String sql = SELECT_BASE + " WHERE s.id_socio = ? ORDER BY a.fecha DESC, a.hora_entrada DESC";
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idSocio);
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapear(rs));
                }
            }
            return asistencias;
        } catch (SQLException e) {
            throw traducir(e, "listar las asistencias del socio");
        }
    }

    @Override
    public Optional<Asistencia> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE a.id_asistencia = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar la asistencia");
        }
    }

    @Override
    public Asistencia insertar(Asistencia asistencia) {
        String sql = """
                INSERT INTO asistencias (id_socio, fecha, hora_entrada)
                VALUES (?, ?, ?)
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, asistencia.getSocio().getId());
            sentencia.setDate(2, Date.valueOf(asistencia.getFecha()));
            sentencia.setTime(3, Time.valueOf(asistencia.getHoraEntrada()));

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar la asistencia.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    asistencia.setId(claves.getInt(1));
                }
            }
            return asistencia;
        } catch (SQLException e) {
            throw traducir(e, "registrar la asistencia");
        }
    }

    @Override
    public boolean actualizar(Asistencia asistencia) {
        String sql = """
                UPDATE asistencias
                   SET id_socio = ?, fecha = ?, hora_entrada = ?
                 WHERE id_asistencia = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, asistencia.getSocio().getId());
            sentencia.setDate(2, Date.valueOf(asistencia.getFecha()));
            sentencia.setTime(3, Time.valueOf(asistencia.getHoraEntrada()));
            sentencia.setInt(4, asistencia.getId());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "actualizar la asistencia");
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM asistencias WHERE id_asistencia = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "eliminar la asistencia");
        }
    }

    private Asistencia mapear(ResultSet rs) throws SQLException {
        return new Asistencia(
                rs.getInt("id_asistencia"),
                SocioMapper.mapear(rs),
                rs.getDate("fecha").toLocalDate(),
                rs.getTime("hora_entrada").toLocalTime()
        );
    }

    private PersistenciaException traducir(SQLException e, String accion) {
        return new PersistenciaException(
                "Error al " + accion + " en la base de datos: " + e.getMessage(), e);
    }
}
