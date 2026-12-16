package cl.gymflow.gimnasio.model;

/**
 * Membresía anual: paga 12 meses con 10% de descuento y dura 365 días.
 */
public class MembresiaAnual extends Membresia {

    private static final double DESCUENTO = 0.90;
    private static final int MESES = 12;

    public MembresiaAnual(int id, String nombre, double precioBase, String descripcion) {
        super(id, nombre, precioBase, descripcion);
    }

    public MembresiaAnual(String nombre, double precioBase, String descripcion) {
        this(0, nombre, precioBase, descripcion);
    }

    @Override
    public TipoMembresia getTipo() {
        return TipoMembresia.ANUAL;
    }

    @Override
    public int getDuracionDias() {
        return 365;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * MESES * DESCUENTO;
    }

    @Override
    public double getPrecioMensualEquivalente() {
        return getPrecioBase() * DESCUENTO;
    }

    @Override
    public String getBeneficios() {
        return "Acceso total + 10% de descuento + 2 invitados";
    }
}
