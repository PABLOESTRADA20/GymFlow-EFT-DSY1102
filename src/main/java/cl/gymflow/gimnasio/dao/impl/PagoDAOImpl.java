package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.dao.PagoDAO;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.MetodoPago;
import cl.gymflow.gimnasio.model.Pago;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de pagos.
 */
public class PagoDAOImpl implements PagoDAO {

    private static final String SELECT_BASE = """
            SELECT p.id_pago, p.monto, p.fecha_pago, p.metodo_pago, p.estado AS estado_pago,
                   %s
            FROM pagos p
            INNER JOIN socios s ON s.id_socio = p.id_socio
            INNER JOIN membresias m ON m.id_membresia = s.id_membresia
            """.formatted(SocioMapper.COLUMNAS);

    @Override
    public List<Pago> listar() {
        String sql = SELECT_BASE + " ORDER BY p.fecha_pago DESC, p.id_pago DESC";
        List<Pago> pagos = new ArrayList<>();
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                pagos.add(mapear(rs));
            }
            return pagos;
        } catch (SQLException e) {
            throw traducir(e, "listar los pagos");
        }
    }

    @Override
    public Optional<Pago> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE p.id_pago = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e, "buscar el pago");
        }
    }

    @Override
    public Pago insertar(Pago pago) {
        String sql = """
                INSERT INTO pagos (id_socio, monto, fecha_pago, metodo_pago, estado)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, pago.getSocio().getId());
            sentencia.setDouble(2, pago.getMonto());
            sentencia.setDate(3, Date.valueOf(pago.getFechaPago()));
            sentencia.setString(4, pago.getMetodoPago().name());
            sentencia.setString(5, pago.getEstado().name());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el pago.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    pago.setId(claves.getInt(1));
                }
            }
            return pago;
        } catch (SQLException e) {
            throw traducir(e, "registrar el pago");
        }
    }

    @Override
    public boolean actualizar(Pago pago) {
        String sql = """
                UPDATE pagos
                   SET id_socio = ?, monto = ?, fecha_pago = ?, metodo_pago = ?, estado = ?
                 WHERE id_pago = ?
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, pago.getSocio().getId());
            sentencia.setDouble(2, pago.getMonto());
            sentencia.setDate(3, Date.valueOf(pago.getFechaPago()));
            sentencia.setString(4, pago.getMetodoPago().name());
            sentencia.setString(5, pago.getEstado().name());
            sentencia.setInt(6, pago.getId());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "actualizar el pago");
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM pagos WHERE id_pago = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traducir(e, "eliminar el pago");
        }
    }

    private Pago mapear(ResultSet rs) throws SQLException {
        return new Pago(
                rs.getInt("id_pago"),
                SocioMapper.mapear(rs),
                rs.getBigDecimal("monto").doubleValue(),
                rs.getDate("fecha_pago").toLocalDate(),
                MetodoPago.valueOf(rs.getString("metodo_pago")),
                EstadoPago.valueOf(rs.getString("estado_pago"))
        );
    }

    private PersistenciaException traducir(SQLException e, String accion) {
        return new PersistenciaException(
                "Error al " + accion + " en la base de datos: " + e.getMessage(), e);
    }
}
