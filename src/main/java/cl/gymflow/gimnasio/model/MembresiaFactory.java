package cl.gymflow.gimnasio.model;

/**
 * Fábrica que crea la subclase de Membresia adecuada según el tipo.
 */
public final class MembresiaFactory {

    private MembresiaFactory() {
    }

    public static Membresia crear(int id, TipoMembresia tipo, String nombre,
                                  double precioBase, String descripcion) {
        return switch (tipo) {
            case MENSUAL -> new MembresiaMensual(id, nombre, precioBase, descripcion);
            case ANUAL -> new MembresiaAnual(id, nombre, precioBase, descripcion);
        };
    }
}
