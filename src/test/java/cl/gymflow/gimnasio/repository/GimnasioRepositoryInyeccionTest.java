package cl.gymflow.gimnasio.repository;

import cl.gymflow.gimnasio.dao.memoria.AsistenciaDAOMemoria;
import cl.gymflow.gimnasio.dao.memoria.EntrenadorDAOMemoria;
import cl.gymflow.gimnasio.dao.memoria.MembresiaDAOMemoria;
import cl.gymflow.gimnasio.dao.memoria.PagoDAOMemoria;
import cl.gymflow.gimnasio.dao.memoria.SocioDAOMemoria;
import cl.gymflow.gimnasio.model.Asistencia;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.EstadoSocio;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MembresiaMensual;
import cl.gymflow.gimnasio.model.MetodoPago;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.model.Socio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba el repositorio con implementaciones DAO en memoria, sin base de datos.
 *
 * Demuestra que {@link GimnasioRepository} depende de las interfaces y que la
 * persistencia puede sustituirse sin cambiar las reglas de negocio.
 */
class GimnasioRepositoryInyeccionTest {

    private GimnasioRepository repository;
    private MembresiaDAOMemoria membresias;
    private PagoDAOMemoria pagos;
    private AsistenciaDAOMemoria asistencias;
    private Membresia membresia;

    @BeforeEach
    void preparar() {
        SocioDAOMemoria socios = new SocioDAOMemoria();
        membresias = new MembresiaDAOMemoria();
        pagos = new PagoDAOMemoria();
        EntrenadorDAOMemoria entrenadores = new EntrenadorDAOMemoria();
        asistencias = new AsistenciaDAOMemoria();

        repository = new GimnasioRepository(socios, membresias, pagos, entrenadores, asistencias);

        membresia = new MembresiaMensual("Plan Full", 34990, "Acceso a musculación y clases");
        membresias.insertar(membresia);
    }

    @Test
    void repositoryFuncionaConDaoEnMemoriaSinBaseDeDatos() {
        Socio socio = crearSocio("12345678-5", "Ana", EstadoSocio.ACTIVO);
        repository.insertarSocio(socio);

        assertNotEquals(0, socio.getId());
        assertEquals(1, repository.listarSocios().size());
        assertTrue(repository.buscarSocioPorRut("12345678-5").isPresent());
        assertTrue(repository.existeRutSocio("12345678-5", null));
        assertFalse(repository.existeRutSocio("12345678-5", socio.getId()));
    }

    @Test
    void calculaReportesConColeccionesTipadas() {
        repository.insertarSocio(crearSocio("11111111-1", "Ana", EstadoSocio.ACTIVO));
        repository.insertarSocio(crearSocio("22222222-2", "Luis", EstadoSocio.INACTIVO));

        var reporte = repository.generarReportePorMembresia();

        assertEquals(1, reporte.size());
        assertEquals(2, reporte.get(0).getCantidadSocios());
        assertEquals(69980.0, reporte.get(0).getIngresoMensualEstimado(), 0.001);
        assertEquals(1, repository.listarSociosActivos().size());
    }

    @Test
    void registraPagoYAsistenciaYLosReflejaEnLosReportes() {
        Socio socio = crearSocio("33333333-3", "Carla", EstadoSocio.ACTIVO);
        repository.insertarSocio(socio);

        Pago pago = new Pago(socio, 34990, LocalDate.now(),
                MetodoPago.EFECTIVO, EstadoPago.PAGADO);
        repository.insertarPago(pago);

        assertEquals(34990.0, repository.totalIngresosMesActual(), 0.001);
        assertEquals(34990.0, repository.totalIngresosHistoricos(), 0.001);

        Asistencia asistencia = repository.registrarAsistencia(socio);

        assertNotEquals(0, asistencia.getId());
        assertEquals(1, asistencias.listarPorSocio(socio.getId()).size());
    }

    private Socio crearSocio(String rut, String nombres, EstadoSocio estado) {
        return new Socio(
                rut,
                nombres,
                "Prueba",
                nombres.toLowerCase() + "@example.cl",
                "+56 9 1111 1111",
                LocalDate.of(1995, 1, 1),
                membresia,
                LocalDate.now().minusDays(5),
                estado
        );
    }
}
