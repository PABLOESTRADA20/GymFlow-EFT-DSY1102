package cl.gymflow.gimnasio.model;

public enum EstadoPago {
    PAGADO("Pagado"),
    PENDIENTE("Pendiente"),
    ANULADO("Anulado");

    private final String etiqueta;

    EstadoPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
