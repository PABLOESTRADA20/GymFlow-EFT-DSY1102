package cl.gymflow.gimnasio.consola;

import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.util.FechaUtil;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Lectura de datos por consola con reintentos y control de fin de entrada.
 */
final class LectorConsola {

    /**
     * Se lanza cuando la entrada estándar se cierra (por ejemplo, al terminar
     * una entrada redirigida), para salir limpiamente del menú.
     */
    static final class FinEntrada extends RuntimeException {
        FinEntrada() {
            super(null, null, false, false);
        }
    }

    private final Scanner scanner;
    private final PrintStream out;

    LectorConsola(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    String leerLinea(String mensaje) {
        out.print(mensaje);
        out.flush();
        try {
            if (!scanner.hasNextLine()) {
                throw new FinEntrada();
            }
            return scanner.nextLine().trim();
        } catch (NoSuchElementException | IllegalStateException e) {
            throw new FinEntrada();
        }
    }

    int leerEntero(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                out.println("  Ingresa un número entero válido.");
            }
        }
    }

    int leerEntero(String mensaje, int defecto) {
        String texto = leerLinea(mensaje);
        if (texto.isEmpty()) {
            return defecto;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            out.println("  Valor no válido; se usará " + defecto + ".");
            return defecto;
        }
    }

    double leerMonto(String mensaje) throws ValidacionException {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                return Validador.parseMonto(texto, "monto");
            } catch (ValidacionException e) {
                out.println("  " + e.getMessage());
            }
        }
    }

    double leerMonto(String mensaje, double defecto) throws ValidacionException {
        String texto = leerLinea(mensaje + " [" + defecto + "]: ");
        if (texto.isEmpty()) {
            return defecto;
        }
        return Validador.parseMonto(texto, "monto");
    }

    LocalDate leerFecha(String mensaje) throws ValidacionException {
        String texto = leerLinea(mensaje);
        return FechaUtil.parseFecha(texto, "fecha");
    }

    LocalDate leerFecha(String mensaje, LocalDate defecto) throws ValidacionException {
        String texto = leerLinea(mensaje + " [" + (defecto == null ? "-" : Formato.fecha(defecto)) + "]: ");
        if (texto.isEmpty()) {
            return defecto;
        }
        return FechaUtil.parseFecha(texto, "fecha");
    }

    boolean confirmar(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje + " (s/n): ").toLowerCase();
            if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("no")) {
                return false;
            }
            out.println("  Responde 's' o 'n'.");
        }
    }
}
