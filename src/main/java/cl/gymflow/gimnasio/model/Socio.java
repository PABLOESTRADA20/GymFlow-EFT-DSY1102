package cl.gymflow.gimnasio.model;

import java.time.LocalDate;

/**
 * Socio del gimnasio. Colabora con una Membresia y con sus pagos/asistencias.
 */
public class Socio extends Persona {

    private LocalDate fechaNacimiento;
    private Membresia membresia;
    private LocalDate fechaInicio;
    private EstadoSocio estado;

    public Socio(int id, String rut, String nombres, String apellidos, String email, String telefono,
                 LocalDate fechaNacimiento, Membresia membresia, LocalDate fechaInicio, EstadoSocio estado) {
        super(id, rut, nombres, apellidos, email, telefono);
        this.fechaNacimiento = fechaNacimiento;
        this.membresia = membresia;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
    }

    public Socio(String rut, String nombres, String apellidos, String email, String telefono,
                 LocalDate fechaNacimiento, Membresia membresia, LocalDate fechaInicio, EstadoSocio estado) {
        this(0, rut, nombres, apellidos, email, telefono, fechaNacimiento, membresia, fechaInicio, estado);
    }

    @Override
    public String getRol() {
        return "Socio";
    }

    /**
     * Calcula la fecha de vencimiento a partir del inicio y la duración de la membresía.
     */
    public LocalDate getFechaVencimiento() {
        if (membresia == null || fechaInicio == null) {
            return null;
        }
        return fechaInicio.plusDays(membresia.getDuracionDias());
    }

    public boolean isActivo() {
        return estado == EstadoSocio.ACTIVO;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Membresia getMembresia() {
        return membresia;
    }

    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public EstadoSocio getEstado() {
        return estado;
    }

    public void setEstado(EstadoSocio estado) {
        this.estado = estado;
    }
}
