package cl.gymflow.gimnasio.dao.impl;

import cl.gymflow.gimnasio.model.EstadoSocio;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MembresiaFactory;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.model.TipoMembresia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Convierte una fila SQL (socio + membresía) en un objeto del modelo.
 */
final class SocioMapper {

    static final String COLUMNAS = """
            s.id_socio, s.rut, s.nombres, s.apellidos, s.email, s.telefono,
            s.fecha_nacimiento, s.fecha_inicio, s.estado AS estado_socio,
            m.id_membresia, m.tipo, m.nombre AS nombre_membresia, m.precio_base, m.descripcion
            """;

    private SocioMapper() {
    }

    static Socio mapear(ResultSet rs) throws SQLException {
        Membresia membresia = MembresiaFactory.crear(
                rs.getInt("id_membresia"),
                TipoMembresia.valueOf(rs.getString("tipo")),
                rs.getString("nombre_membresia"),
                rs.getBigDecimal("precio_base").doubleValue(),
                rs.getString("descripcion")
        );

        return new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("email"),
                rs.getString("telefono"),
                leerFecha(rs, "fecha_nacimiento"),
                membresia,
                leerFecha(rs, "fecha_inicio"),
                EstadoSocio.valueOf(rs.getString("estado_socio"))
        );
    }

    private static LocalDate leerFecha(ResultSet rs, String columna) throws SQLException {
        java.sql.Date fecha = rs.getDate(columna);
        return fecha == null ? null : fecha.toLocalDate();
    }
}
