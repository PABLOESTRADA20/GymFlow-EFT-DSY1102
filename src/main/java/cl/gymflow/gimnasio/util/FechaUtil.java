package cl.gymflow.gimnasio.util;

import cl.gymflow.gimnasio.exception.ValidacionException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utilidades para fechas de vencimiento y lectura de fechas por consola.
 */
public final class FechaUtil {

    private static final DateTimeFormatter[] FORMATOS = {
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
    };

    private FechaUtil() {
    }

    /**
     * Convierte un texto ingresado por consola en fecha. Acepta los formatos
     * dd-MM-yyyy, dd/MM/yyyy y yyyy-MM-dd.
     */
    public static LocalDate parseFecha(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        String valor = texto.trim();
        for (DateTimeFormatter formato : FORMATOS) {
            try {
                return LocalDate.parse(valor, formato);
            } catch (DateTimeParseException ignored) {
                // Se prueba el siguiente formato disponible.
            }
        }
        throw new ValidacionException(
                "El campo " + campo + " debe tener una fecha válida (dd-MM-yyyy).");
    }

    public static long diasRestantes(LocalDate fecha) {
        if (fecha == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), fecha);
    }

    public static boolean estaPorVencer(LocalDate fecha, int dias) {
        if (fecha == null) {
            return false;
        }
        LocalDate hoy = LocalDate.now();
        return !fecha.isBefore(hoy) && !fecha.isAfter(hoy.plusDays(dias));
    }

    public static String textoDiasRestantes(LocalDate fecha) {
        long dias = diasRestantes(fecha);
        if (dias < 0) {
            return "Vencida hace " + Math.abs(dias) + " días";
        }
        if (dias == 0) {
            return "Vence hoy";
        }
        return "En " + dias + " días";
    }
}
