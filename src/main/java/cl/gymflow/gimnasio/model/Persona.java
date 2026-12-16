package cl.gymflow.gimnasio.model;

import java.util.Objects;

/**
 * Clase base para las personas del gimnasio.
 * Aplica encapsulamiento y define el comportamiento común de sus subclases.
 */
public abstract class Persona {

    private int id;
    private String rut;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;

    protected Persona(int id, String rut, String nombres, String apellidos, String email, String telefono) {
        this.id = id;
        this.rut = rut;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
    }

    protected Persona(String rut, String nombres, String apellidos, String email, String telefono) {
        this(0, rut, nombres, apellidos, email, telefono);
    }

    /**
     * Cada subclase indica su rol dentro del gimnasio.
     */
    public abstract String getRol();

    public String getNombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Persona persona)) {
            return false;
        }
        return id != 0 && id == persona.id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? Objects.hash(rut) : Integer.hashCode(id);
    }
}
