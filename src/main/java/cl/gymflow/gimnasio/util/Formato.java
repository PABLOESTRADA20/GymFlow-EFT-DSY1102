package cl.gymflow.gimnasio.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatos comunes para la interfaz (moneda, fechas, horas y RUT).
 */
public final class Formato {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy", LOCALE_CL);
    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", LOCALE_CL);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", LOCALE_CL);
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_CL);
    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(LOCALE_CL);

    private Formato() {
    }

    public static String moneda(double valor) {
        return MONEDA.format(valor);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "-" : FECHA.format(fecha);
    }

    public static String fechaLarga(LocalDate fecha) {
        if (fecha == null) {
            return "-";
        }
        String texto = FECHA_LARGA.format(fecha);
        return texto.isEmpty() ? texto : texto.substring(0, 1).toUpperCase(LOCALE_CL) + texto.substring(1);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "-" : HORA.format(hora);
    }

    public static String mes(YearMonth periodo) {
        if (periodo == null) {
            return "-";
        }
        String texto = MES.format(periodo);
        return texto.isEmpty() ? texto : texto.substring(0, 1).toUpperCase(LOCALE_CL) + texto.substring(1);
    }

    /**
     * Da formato chileno al RUT: 12345678-5 -> 12.345.678-5
     */
    public static String rut(String rut) {
        if (rut == null || rut.isBlank()) {
            return "-";
        }
        String limpio = rut.replace(".", "").replace("-", "").trim();
        if (limpio.length() < 2) {
            return rut;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1).toUpperCase(LOCALE_CL);
        StringBuilder resultado = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            resultado.insert(0, cuerpo.charAt(i));
            contador++;
            if (contador % 3 == 0 && i > 0) {
                resultado.insert(0, '.');
            }
        }
        return resultado + "-" + dv;
    }
}
