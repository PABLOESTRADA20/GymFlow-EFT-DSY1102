package cl.gymflow.gimnasio.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Utilidades para el cálculo de vencimientos.
 */
public final class FechaUtil {

    private FechaUtil() {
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
