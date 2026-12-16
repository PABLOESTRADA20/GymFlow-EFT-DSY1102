package cl.gymflow.gimnasio;

import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.repository.RepositoryFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integración contra la base de datos real.
 * Ejecutar con: mvn -Ddb.test=true test
 */
@EnabledIfSystemProperty(named = "db.test", matches = "true")
class RepositorySmokeTest {

    @Test
    void listaDatosYGeneraReportes() {
        GimnasioRepository repository = RepositoryFactory.crear();

        var socios = repository.listarSocios();
        var membresias = repository.listarMembresias();
        var pagos = repository.listarPagos();
        var asistencias = repository.listarAsistencias();

        System.out.println("Socios: " + socios.size());
        System.out.println("Membresías: " + membresias.size());
        System.out.println("Pagos: " + pagos.size());
        System.out.println("Asistencias: " + asistencias.size());

        assertFalse(socios.isEmpty());
        assertFalse(membresias.isEmpty());
        assertFalse(pagos.isEmpty());

        var reporteMembresias = repository.generarReportePorMembresia();
        var reporteIngresos = repository.generarReporteIngresosPorMes();
        var porVencer = repository.obtenerSociosPorVencer(30);

        reporteMembresias.forEach(r -> System.out.println(
                "Membresía " + r.getMembresia() + ": " + r.getCantidadSocios()
                        + " socios, ingreso mensual " + r.getIngresoMensualEstimado()));
        reporteIngresos.forEach(r -> System.out.println(
                "Mes " + r.getPeriodo() + ": " + r.getCantidadPagos()
                        + " pagos, total " + r.getTotal()));
        System.out.println("Por vencer en 30 días: " + porVencer.size());

        assertFalse(reporteMembresias.isEmpty());
        assertTrue(repository.totalIngresosHistoricos() > 0);
    }
}
