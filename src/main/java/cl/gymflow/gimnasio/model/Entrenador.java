package cl.gymflow.gimnasio.model;

/**
 * Entrenador del gimnasio. Hereda de Persona y agrega su especialidad.
 */
public class Entrenador extends Persona {

    private String especialidad;

    public Entrenador(int id, String rut, String nombres, String apellidos, String email,
                      String telefono, String especialidad) {
        super(id, rut, nombres, apellidos, email, telefono);
        this.especialidad = especialidad;
    }

    public Entrenador(String rut, String nombres, String apellidos, String email,
                      String telefono, String especialidad) {
        this(0, rut, nombres, apellidos, email, telefono, especialidad);
    }

    @Override
    public String getRol() {
        return "Entrenador";
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }
}
