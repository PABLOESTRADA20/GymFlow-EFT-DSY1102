package cl.gymflow.gimnasio.model;

/**
 * Membresía mensual: paga el precio base y dura 30 días.
 */
public class MembresiaMensual extends Membresia {

    public MembresiaMensual(int id, String nombre, double precioBase, String descripcion) {
        super(id, nombre, precioBase, descripcion);
    }

    public MembresiaMensual(String nombre, double precioBase, String descripcion) {
        this(0, nombre, precioBase, descripcion);
    }

    @Override
    public TipoMembresia getTipo() {
        return TipoMembresia.MENSUAL;
    }

    @Override
    public int getDuracionDias() {
        return 30;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase();
    }

    @Override
    public double getPrecioMensualEquivalente() {
        return getPrecioBase();
    }

    @Override
    public String getBeneficios() {
        return "Acceso a musculación y clases grupales";
    }
}
