package cl.gymflow.gimnasio.util;

import cl.gymflow.gimnasio.exception.ValidacionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Validaciones de datos de entrada reutilizables por la capa de consola.
 */
public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO = Pattern.compile("^[+]?[0-9\\s()-]{6,20}$");
    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L} ]{2,60}$");

    private Validador() {
    }

    public static String requerido(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /**
     * Valida el RUT chileno y lo devuelve normalizado sin puntos: 12345678-5.
     */
    public static String validarRut(String rut) throws ValidacionException {
        String valor = requerido(rut, "RUT")
                .replace(".", "")
                .replace(" ", "")
                .toUpperCase();
        if (!valor.matches("\\d{7,8}-[0-9K]")) {
            throw new ValidacionException("El RUT debe tener el formato 12.345.678-5.");
        }
        String[] partes = valor.split("-");
        String cuerpo = partes[0];
        char dv = partes[1].charAt(0);
        char esperado = calcularDv(cuerpo);
        if (dv != esperado) {
            throw new ValidacionException("El RUT ingresado no es válido (dígito verificador incorrecto).");
        }
        return cuerpo + "-" + dv;
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return Character.forDigit(resto, 10);
    }

    public static String validarNombre(String valor, String campo) throws ValidacionException {
        String nombre = requerido(valor, campo);
        if (!NOMBRE.matcher(nombre).matches()) {
            throw new ValidacionException(
                    "El campo " + campo + " solo debe contener letras y espacios (2 a 60 caracteres).");
        }
        return nombre;
    }

    public static String validarEmail(String email) throws ValidacionException {
        if (email == null || email.isBlank()) {
            return "";
        }
        String valor = email.trim();
        if (!EMAIL.matcher(valor).matches()) {
            throw new ValidacionException("El correo electrónico no tiene un formato válido.");
        }
        return valor;
    }

    public static String validarTelefono(String telefono) throws ValidacionException {
        if (telefono == null || telefono.isBlank()) {
            return "";
        }
        String valor = telefono.trim();
        if (!TELEFONO.matcher(valor).matches()) {
            throw new ValidacionException(
                    "El teléfono debe contener entre 6 y 20 dígitos (puede incluir +, espacios o guiones).");
        }
        return valor;
    }

    /**
     * Acepta montos como 29990, 29.990 o 29.990,50.
     */
    public static double parseMonto(String valor, String campo) throws ValidacionException {
        String texto = requerido(valor, campo);
        texto = normalizarNumero(texto);
        try {
            double numero = Double.parseDouble(texto);
            if (numero <= 0) {
                throw new ValidacionException("El campo " + campo + " debe ser mayor que cero.");
            }
            if (numero > 100_000_000) {
                throw new ValidacionException("El campo " + campo + " excede el monto permitido.");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un número válido.");
        }
    }

    private static String normalizarNumero(String texto) {
        String limpio = texto.trim().replace(" ", "");
        boolean tieneComa = limpio.contains(",");
        boolean tienePunto = limpio.contains(".");

        if (tieneComa && tienePunto) {
            // Formato chileno: 29.990,50 -> 29990.50
            return limpio.replace(".", "").replace(",", ".");
        }
        if (tieneComa) {
            return limpio.replace(",", ".");
        }
        if (tienePunto) {
            String[] partes = limpio.split("\\.");
            boolean miles = partes.length > 1 && partes[partes.length - 1].length() == 3;
            if (miles) {
                return limpio.replace(".", "");
            }
        }
        return limpio;
    }

    public static void validarFechaNoFutura(LocalDate fecha, String campo) throws ValidacionException {
        if (fecha == null) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("El campo " + campo + " no puede ser una fecha futura.");
        }
    }

    public static void validarFechaNacimiento(LocalDate fecha) throws ValidacionException {
        if (fecha == null) {
            return;
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de nacimiento no puede ser futura.");
        }
        if (fecha.isBefore(LocalDate.now().minusYears(120))) {
            throw new ValidacionException("La fecha de nacimiento no es válida.");
        }
    }

    public static void validarLongitud(String valor, String campo, int maximo) throws ValidacionException {
        if (valor != null && valor.length() > maximo) {
            throw new ValidacionException(
                    "El campo " + campo + " no puede superar los " + maximo + " caracteres.");
        }
    }

    /**
     * Valida un entero dentro de un rango inclusivo.
     * Sobrecarga usada para la edad del socio.
     */
    public static void validarRango(int valor, int minimo, int maximo, String campo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(
                    "El campo " + campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    /**
     * Valida un decimal dentro de un rango inclusivo.
     * Sobrecarga usada para el precio base de la membresía.
     */
    public static void validarRango(double valor, double minimo, double maximo, String campo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo " + campo + " debe estar entre "
                    + numero(minimo) + " y " + numero(maximo) + ".");
        }
    }

    private static String numero(double valor) {
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }
}
