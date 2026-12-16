package cl.gymflow.gimnasio;

import cl.gymflow.gimnasio.consola.ConsolaGymFlow;
import cl.gymflow.gimnasio.database.DatabaseConnection;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.repository.RepositoryFactory;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Punto de entrada de GymFlow (aplicación de consola).
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        try {
            DatabaseConnection.probarConexion();
        } catch (SQLException | ExceptionInInitializerError e) {
            System.out.println("No se pudo conectar a MySQL.");
            System.out.println("Verifica que el servicio MySQL de XAMPP esté iniciado, que la base");
            System.out.println("gimnasio_db exista y que los datos de db.properties sean correctos.");
            System.out.println("Detalle: " + e.getMessage());
            return;
        }

        GimnasioRepository repository = RepositoryFactory.crear();
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsolaGymFlow(repository, scanner, System.out).iniciar();
        }
    }
}
