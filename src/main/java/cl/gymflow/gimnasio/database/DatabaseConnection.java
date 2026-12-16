package cl.gymflow.gimnasio.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase centralizada para obtener y liberar conexiones a la base de datos.
 * Los parámetros se leen desde src/main/resources/db.properties.
 */
public final class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new IllegalStateException("No se encontró el archivo db.properties en resources.");
            }
            CONFIG.load(input);
            String driver = CONFIG.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "No se pudo inicializar la configuración de la base de datos: " + e.getMessage());
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Obtiene una conexión nueva. El llamador debe cerrarla con try-with-resources
     * o mediante {@link #close(AutoCloseable...)}.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password", "")
        );
    }

    /**
     * Cierra uno o más recursos de base de datos sin propagar errores.
     */
    public static void close(AutoCloseable... recursos) {
        for (AutoCloseable recurso : recursos) {
            if (recurso != null) {
                try {
                    recurso.close();
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "No se pudo cerrar un recurso de base de datos.", e);
                }
            }
        }
    }

    /**
     * Verifica que la configuración permita establecer una conexión válida.
     */
    public static void probarConexion() throws SQLException {
        try (Connection conexion = getConnection()) {
            if (!conexion.isValid(3)) {
                throw new SQLException("La conexión no es válida.");
            }
        }
    }
}
