package cl.gymflow.gimnasio.util;

import cl.gymflow.gimnasio.exception.ValidacionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "12345678-5", "9876543-3", "15678432-K", "18765432-7",
            "20111222-2", "13456789-9", "14789123-7", "16543210-K",
            "17654321-3", "19876543-0", "21345678-4", "22333444-K",
            "23456789-6", "24567890-8"
    })
    void aceptaRutsValidosDelScript(String rut) throws ValidacionException {
        assertEquals(rut, Validador.validarRut(rut));
    }

    @Test
    void normalizaRutConPuntosYMinnuscula() throws ValidacionException {
        assertEquals("15678432-K", Validador.validarRut("15.678.432-k"));
    }

    @Test
    void rechazaRutConDigitoVerificadorIncorrecto() {
        assertThrows(ValidacionException.class, () -> Validador.validarRut("12345678-9"));
    }

    @Test
    void rechazaRutConFormatoInvalido() {
        assertThrows(ValidacionException.class, () -> Validador.validarRut("123-5"));
        assertThrows(ValidacionException.class, () -> Validador.validarRut(""));
    }

    @Test
    void interpretaMontosEnDistintosFormatos() throws ValidacionException {
        assertEquals(29990.0, Validador.parseMonto("29990", "precio"));
        assertEquals(29990.0, Validador.parseMonto("29.990", "precio"));
        assertEquals(29990.5, Validador.parseMonto("29.990,50", "precio"));
        assertEquals(29990.5, Validador.parseMonto("29990,50", "precio"));
    }

    @Test
    void rechazaMontosInvalidos() {
        assertThrows(ValidacionException.class, () -> Validador.parseMonto("0", "precio"));
        assertThrows(ValidacionException.class, () -> Validador.parseMonto("-5000", "precio"));
        assertThrows(ValidacionException.class, () -> Validador.parseMonto("abc", "precio"));
    }

    @Test
    void validaEmailYTelefono() throws ValidacionException {
        assertEquals("socio@example.cl", Validador.validarEmail(" socio@example.cl "));
        assertEquals("", Validador.validarEmail(""));
        assertEquals("+56 9 1234 5678", Validador.validarTelefono("+56 9 1234 5678"));
        assertThrows(ValidacionException.class, () -> Validador.validarEmail("correo-invalido"));
        assertThrows(ValidacionException.class, () -> Validador.validarTelefono("abc"));
    }

    @Test
    void validarRangoAceptaValoresDentroDelRango() throws ValidacionException {
        assertDoesNotThrow(() -> Validador.validarRango(30, 14, 120, "edad"));
        assertDoesNotThrow(() -> Validador.validarRango(29990.0, 1000, 100_000_000, "precio"));
    }

    @Test
    void validarRangoRechazaValoresFueraDelRango() {
        assertThrows(ValidacionException.class,
                () -> Validador.validarRango(13, 14, 120, "edad"));
        assertThrows(ValidacionException.class,
                () -> Validador.validarRango(500.0, 1000, 100_000_000, "precio"));
    }
}
