package cl.gymflow.gimnasio.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del formateo y escritura de reportes en CSV.
 */
class CsvUtilTest {

    @Test
    @DisplayName("Un valor simple se mantiene sin cambios")
    void valorSimple() {
        assertEquals("Plan Full", CsvUtil.escapar("Plan Full"));
    }

    @Test
    @DisplayName("Un valor nulo se convierte en texto vacío")
    void valorNulo() {
        assertEquals("", CsvUtil.escapar(null));
    }

    @Test
    @DisplayName("Un texto vacío no se entrecomilla")
    void textoVacio() {
        assertEquals("", CsvUtil.escapar(""));
    }

    @Test
    @DisplayName("El separador punto y coma obliga a entrecomillar")
    void separadorEntreComillas() {
        assertEquals("\"Sede Centro; Turno mañana\"",
                CsvUtil.escapar("Sede Centro; Turno mañana"));
    }

    @Test
    @DisplayName("Las comillas internas se duplican")
    void comillasDuplicadas() {
        assertEquals("\"Plan \"\"Premium\"\"\"",
                CsvUtil.escapar("Plan \"Premium\""));
    }

    @Test
    @DisplayName("Los saltos de línea obligan a entrecomillar")
    void saltoDeLinea() {
        assertEquals("\"Linea 1\nLinea 2\"",
                CsvUtil.escapar("Linea 1\nLinea 2"));
    }

    @Test
    @DisplayName("El archivo CSV incluye BOM, encabezados y filas escapadas")
    void escribeArchivoCsv(@TempDir Path tempDir) throws IOException {
        Path destino = tempDir.resolve("reportes/asistencias.csv");

        CsvUtil.escribir(destino,
                List.of("Socio", "Observación"),
                List.of(List.of("Ana; Pérez", "Turno \"mañana\"")));

        String contenido = Files.readString(destino, StandardCharsets.UTF_8);
        assertTrue(contenido.startsWith("\uFEFF"));
        assertTrue(contenido.contains("Socio;Observación"));
        assertTrue(contenido.contains("\"Ana; Pérez\";\"Turno \"\"mañana\"\"\""));
    }
}
