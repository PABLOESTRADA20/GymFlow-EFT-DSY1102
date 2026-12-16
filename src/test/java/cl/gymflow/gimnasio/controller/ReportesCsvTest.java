package cl.gymflow.gimnasio.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas del formateo de campos para la exportación de reportes a CSV.
 */
class ReportesCsvTest {

    @Test
    @DisplayName("Un valor simple se mantiene sin cambios")
    void valorSimple() {
        assertEquals("Plan Full", ReportesController.escaparCsv("Plan Full"));
    }

    @Test
    @DisplayName("Un valor nulo se convierte en texto vacío")
    void valorNulo() {
        assertEquals("", ReportesController.escaparCsv(null));
    }

    @Test
    @DisplayName("Un texto vacío no se entrecomilla")
    void textoVacio() {
        assertEquals("", ReportesController.escaparCsv(""));
    }

    @Test
    @DisplayName("El separador punto y coma obliga a entrecomillar")
    void separadorEntreComillas() {
        assertEquals("\"Sede Centro; Turno mañana\"",
                ReportesController.escaparCsv("Sede Centro; Turno mañana"));
    }

    @Test
    @DisplayName("Las comillas internas se duplican")
    void comillasDuplicadas() {
        assertEquals("\"Plan \"\"Premium\"\"\"",
                ReportesController.escaparCsv("Plan \"Premium\""));
    }

    @Test
    @DisplayName("Los saltos de línea obligan a entrecomillar")
    void saltoDeLinea() {
        assertEquals("\"Linea 1\nLinea 2\"",
                ReportesController.escaparCsv("Linea 1\nLinea 2"));
    }
}
