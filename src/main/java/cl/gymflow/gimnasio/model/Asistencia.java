package cl.gymflow.gimnasio.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Registro de asistencia de un socio al gimnasio.
 */
public class Asistencia {

    private int id;
    private Socio socio;
    private LocalDate fecha;
    private LocalTime horaEntrada;

    public Asistencia(int id, Socio socio, LocalDate fecha, LocalTime horaEntrada) {
        this.id = id;
        this.socio = socio;
        this.fecha = fecha;
        this.horaEntrada = horaEntrada;
    }

    public Asistencia(Socio socio, LocalDate fecha, LocalTime horaEntrada) {
        this(0, socio, fecha, horaEntrada);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    @Override
    public String toString() {
        return "Asistencia #" + id + " - " + (socio != null ? socio.getNombreCompleto() : "Sin socio");
    }
}
