package cl.gymflow.gimnasio.model;

public enum TipoMembresia {
    MENSUAL("Mensual"),
    ANUAL("Anual");

    private final String etiqueta;

    TipoMembresia(String etiqueta) {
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
