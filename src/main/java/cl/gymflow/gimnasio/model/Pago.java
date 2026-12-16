package cl.gymflow.gimnasio.model;

import java.time.LocalDate;

/**
 * Pago realizado por un socio.
 */
public class Pago {

    private int id;
    private Socio socio;
    private double monto;
    private LocalDate fechaPago;
    private MetodoPago metodoPago;
    private EstadoPago estado;

    public Pago(int id, Socio socio, double monto, LocalDate fechaPago,
                MetodoPago metodoPago, EstadoPago estado) {
        this.id = id;
        this.socio = socio;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.metodoPago = metodoPago;
        this.estado = estado;
    }

    public Pago(Socio socio, double monto, LocalDate fechaPago,
                MetodoPago metodoPago, EstadoPago estado) {
        this(0, socio, monto, fechaPago, metodoPago, estado);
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

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public void setEstado(EstadoPago estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Pago #" + id + " - " + (socio != null ? socio.getNombreCompleto() : "Sin socio");
    }
}
