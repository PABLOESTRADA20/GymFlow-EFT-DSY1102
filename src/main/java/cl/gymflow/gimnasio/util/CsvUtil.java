package cl.gymflow.gimnasio.util;

import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Utilidades para exportar reportes a CSV compatible con Excel.
 * Usa punto y coma como separador y BOM UTF-8 para conservar los acentos.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    /**
     * Protege los valores que contienen el separador, comillas o saltos de
     * línea para que el CSV se mantenga válido.
     */
    public static String escapar(String valor) {
        String texto = valor == null ? "" : valor;
        if (texto.contains(";") || texto.contains("\"")
                || texto.contains("\n") || texto.contains("\r")) {
            return '"' + texto.replace("\"", "\"\"") + '"';
        }
        return texto;
    }

    /**
     * Escribe un archivo CSV con encabezados y filas. Crea las carpetas
     * necesarias si no existen.
     */
    public static void escribir(Path destino, List<String> encabezados, List<List<String>> filas)
            throws IOException {
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            escritor.write('\uFEFF');
            escribirFila(escritor, encabezados);
            for (List<String> fila : filas) {
                escribirFila(escritor, fila);
            }
        }
    }

    private static void escribirFila(BufferedWriter escritor, List<String> valores) throws IOException {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < valores.size(); i++) {
            if (i > 0) {
                linea.append(';');
            }
            linea.append(escapar(valores.get(i)));
        }
        escritor.write(linea.toString());
        escritor.newLine();
    }
}
