package cl.gymflow.gimnasio.dto;

/**
 * Fila del reporte de socios agrupados por membresía.
 */
public class ReporteMembresia {

    private final String membresia;
    private final String tipo;
    private final int cantidadSocios;
    private final double ingresoMensualEstimado;

    public ReporteMembresia(String membresia, String tipo, int cantidadSocios,
                            double ingresoMensualEstimado) {
        this.membresia = membresia;
        this.tipo = tipo;
        this.cantidadSocios = cantidadSocios;
        this.ingresoMensualEstimado = ingresoMensualEstimado;
    }

    public String getMembresia() {
        return membresia;
    }

    public String getTipo() {
        return tipo;
    }

    public int getCantidadSocios() {
        return cantidadSocios;
    }

    public double getIngresoMensualEstimado() {
        return ingresoMensualEstimado;
    }
}
