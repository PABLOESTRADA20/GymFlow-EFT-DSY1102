package cl.gymflow.gimnasio;

import cl.gymflow.gimnasio.model.Asistencia;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.EstadoSocio;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MetodoPago;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.repository.RepositoryFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integración que verifica que los datos agregados a un socio
 * (pago y asistencia) quedan guardados en MySQL y se recuperan al crear un
 * repositorio nuevo, simulando el reinicio de la aplicación.
 * Ejecutar con: mvnw.cmd "-Ddb.test=true" test
 */
@EnabledIfSystemProperty(named = "db.test", matches = "true")
class PersistenciaDatosIntegracionTest {

    private static final String RUT_PRUEBA = "11111111-1";

    @Test
    void pagoYAsistenciaDeUnSocioSeMantienenEnLaBaseDeDatos() {
        GimnasioRepository repository = RepositoryFactory.crear();

        // Limpia un registro de prueba que haya quedado de una ejecución anterior.
        repository.buscarSocioPorRut(RUT_PRUEBA).ifPresent(socio -> repository.eliminarSocio(socio.getId()));

        Membresia membresia = repository.listarMembresias().get(0);
        Socio socio = new Socio(
                RUT_PRUEBA,
                "Prueba",
                "Persistencia",
                "prueba.persistencia@example.cl",
                "+56 9 1111 1111",
                LocalDate.of(1995, 1, 1),
                membresia,
                LocalDate.now(),
                EstadoSocio.ACTIVO
        );
        repository.insertarSocio(socio);

        try {
            int idSocio = socio.getId();
            assertTrue(idSocio > 0, "El socio debe recibir un ID generado por MySQL.");

            Pago pago = repository.insertarPago(new Pago(
                    socio, 34990, LocalDate.now(), MetodoPago.EFECTIVO, EstadoPago.PAGADO));
            Asistencia asistencia = repository.registrarAsistencia(socio);
            assertTrue(pago.getId() > 0, "El pago debe recibir un ID generado por MySQL.");
            assertTrue(asistencia.getId() > 0, "La asistencia debe recibir un ID generado por MySQL.");

            // Se crea otro repositorio con conexiones nuevas para simular el reinicio de la app.
            GimnasioRepository recargado = RepositoryFactory.crear();

            Socio socioRecuperado = recargado.buscarSocioPorRut(RUT_PRUEBA).orElseThrow();
            assertEquals(idSocio, socioRecuperado.getId());
            assertEquals("Prueba", socioRecuperado.getNombres());

            boolean pagoPersistido = recargado.listarPagos().stream()
                    .anyMatch(p -> p.getId() == pago.getId()
                            && p.getSocio().getId() == idSocio
                            && Math.abs(p.getMonto() - 34990) < 0.001
                            && p.getEstado() == EstadoPago.PAGADO);
            assertTrue(pagoPersistido, "El pago agregado al socio debe seguir en la base de datos.");

            boolean asistenciaPersistida = recargado.listarAsistencias().stream()
                    .anyMatch(a -> a.getId() == asistencia.getId()
                            && a.getSocio().getId() == idSocio);
            assertTrue(asistenciaPersistida, "La asistencia agregada al socio debe seguir en la base de datos.");
        } finally {
            repository.eliminarSocio(socio.getId());
        }

        // Al eliminar el socio, las claves foráneas ON DELETE CASCADE limpian pago y asistencia.
        GimnasioRepository verificacion = RepositoryFactory.crear();
        assertFalse(verificacion.buscarSocioPorRut(RUT_PRUEBA).isPresent());
    }
}
