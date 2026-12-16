package cl.gymflow.gimnasio.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MembresiaTest {

    @Test
    void laFabricaCreaLaSubclaseCorrecta() {
        assertInstanceOf(MembresiaMensual.class,
                MembresiaFactory.crear(1, TipoMembresia.MENSUAL, "Full", 30000, ""));
        assertInstanceOf(MembresiaAnual.class,
                MembresiaFactory.crear(2, TipoMembresia.ANUAL, "Premium", 30000, ""));
    }

    @Test
    void laMembresiaMensualCobraElPrecioBase() {
        Membresia membresia = new MembresiaMensual("Full", 34990, "");
        assertEquals(30, membresia.getDuracionDias());
        assertEquals(34990, membresia.calcularPrecioFinal(), 0.01);
        assertEquals(34990, membresia.getPrecioMensualEquivalente(), 0.01);
    }

    @Test
    void laMembresiaAnualAplicaDescuentoYDoceMeses() {
        Membresia membresia = new MembresiaAnual("Premium", 29990, "");
        assertEquals(365, membresia.getDuracionDias());
        assertEquals(323892, membresia.calcularPrecioFinal(), 0.01);
        assertEquals(26991, membresia.getPrecioMensualEquivalente(), 0.01);
    }

    @Test
    void elPolimorfismoCalculaElVencimientoSegunElPlan() {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        Socio mensual = new Socio("12345678-5", "Ana", "Pérez", "", "",
                LocalDate.of(1990, 1, 1), new MembresiaMensual("Full", 30000, ""),
                inicio, EstadoSocio.ACTIVO);
        Socio anual = new Socio("9876543-3", "Luis", "Soto", "", "",
                LocalDate.of(1990, 1, 1), new MembresiaAnual("Premium", 30000, ""),
                inicio, EstadoSocio.ACTIVO);

        assertEquals(LocalDate.of(2026, 1, 31), mensual.getFechaVencimiento());
        assertEquals(LocalDate.of(2027, 1, 1), anual.getFechaVencimiento());
        assertTrue(mensual.isActivo());
        assertEquals("Socio", mensual.getRol());
    }
}
