package cl.gymflow.gimnasio.dto;

import java.time.YearMonth;

/**
 * Fila del reporte de ingresos agrupados por mes.
 */
public class ReporteIngresoMes {

    private final YearMonth periodo;
    private final int cantidadPagos;
    private final double total;

    public ReporteIngresoMes(YearMonth periodo, int cantidadPagos, double total) {
        this.periodo = periodo;
        this.cantidadPagos = cantidadPagos;
        this.total = total;
    }

    public YearMonth getPeriodo() {
        return periodo;
    }

    public int getCantidadPagos() {
        return cantidadPagos;
    }

    public double getTotal() {
        return total;
    }
}
