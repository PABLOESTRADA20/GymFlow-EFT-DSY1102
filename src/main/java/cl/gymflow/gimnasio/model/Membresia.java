package cl.gymflow.gimnasio.model;

import java.util.Objects;

/**
 * Clase abstracta que representa un plan de membresía.
 * Las subclases definen duración, precio final y beneficios.
 */
public abstract class Membresia {

    private int id;
    private String nombre;
    private double precioBase;
    private String descripcion;

    protected Membresia(int id, String nombre, double precioBase, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.descripcion = descripcion;
    }

    public abstract TipoMembresia getTipo();

    public abstract int getDuracionDias();

    /**
     * Precio total que paga el socio por el período completo de la membresía.
     */
    public abstract double calcularPrecioFinal();

    /**
     * Equivalente mensual del plan, útil para reportes comparativos.
     */
    public abstract double getPrecioMensualEquivalente();

    public abstract String getBeneficios();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return nombre + " (" + getTipo() + ")";
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Membresia membresia)) {
            return false;
        }
        return id != 0 && id == membresia.id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? Objects.hash(nombre) : Integer.hashCode(id);
    }
}
