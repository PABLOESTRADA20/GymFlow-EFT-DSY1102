package cl.duoc.gimnasio.controller;

import cl.duoc.gimnasio.dto.ReporteIngresoMes;
import cl.duoc.gimnasio.dto.ReporteMembresia;
import cl.duoc.gimnasio.exception.PersistenciaException;
import cl.duoc.gimnasio.model.Asistencia;
import cl.duoc.gimnasio.model.Socio;
import cl.duoc.gimnasio.repository.GimnasioRepository;
import cl.duoc.gimnasio.util.Alertas;
import cl.duoc.gimnasio.util.FechaUtil;
import cl.duoc.gimnasio.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Controlador de la vista de reportes. Genera los datos a partir de las
 * colecciones que devuelve el repositorio.
 */
public class ReportesController implements RepositoryAware, Cargable {

    @FXML
    private Label lblResumenGeneral;
    @FXML
    private Label lblTotalPorMembresia;
    @FXML
    private Label lblTotalIngresos;
    @FXML
    private Label lblTotalPorVencer;
    @FXML
    private Label lblTotalAsistencias;
    @FXML
    private ComboBox<Integer> cmbDias;

    @FXML
    private TableView<ReporteMembresia> tblPorMembresia;
    @FXML
    private TableColumn<ReporteMembresia, String> colRepMembresia;
    @FXML
    private TableColumn<ReporteMembresia, String> colRepTipo;
    @FXML
    private TableColumn<ReporteMembresia, String> colRepCantidad;
    @FXML
    private TableColumn<ReporteMembresia, String> colRepIngreso;

    @FXML
    private TableView<ReporteIngresoMes> tblIngresos;
    @FXML
    private TableColumn<ReporteIngresoMes, String> colIngresoMes;
    @FXML
    private TableColumn<ReporteIngresoMes, String> colIngresoCantidad;
    @FXML
    private TableColumn<ReporteIngresoMes, String> colIngresoTotal;

    @FXML
    private TableView<Socio> tblPorVencer;
    @FXML
    private TableColumn<Socio, String> colVencerSocio;
    @FXML
    private TableColumn<Socio, String> colVencerMembresia;
    @FXML
    private TableColumn<Socio, String> colVencerFecha;
    @FXML
    private TableColumn<Socio, String> colVencerDias;
    @FXML
    private TableColumn<Socio, String> colVencerEstado;

    @FXML
    private TableView<Asistencia> tblAsistencias;
    @FXML
    private TableColumn<Asistencia, String> colAsistenciaSocio;
    @FXML
    private TableColumn<Asistencia, String> colAsistenciaFecha;
    @FXML
    private TableColumn<Asistencia, String> colAsistenciaHora;

    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        cmbDias.setItems(FXCollections.observableArrayList(15, 30, 60));
        cmbDias.setValue(30);
        cmbDias.valueProperty().addListener((observable, anterior, nuevo) -> {
            if (repository != null) {
                cargarDatos();
            }
        });

        colRepMembresia.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getMembresia()));
        colRepTipo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getTipo()));
        colRepCantidad.setCellValueFactory(celda ->
                new SimpleStringProperty(String.valueOf(celda.getValue().getCantidadSocios())));
        colRepIngreso.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().getIngresoMensualEstimado())));

        colIngresoMes.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.mes(celda.getValue().getPeriodo())));
        colIngresoCantidad.setCellValueFactory(celda ->
                new SimpleStringProperty(String.valueOf(celda.getValue().getCantidadPagos())));
        colIngresoTotal.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().getTotal())));

        colVencerSocio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getNombreCompleto()));
        colVencerMembresia.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getMembresia().getNombre()));
        colVencerFecha.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaVencimiento())));
        colVencerDias.setCellValueFactory(celda ->
                new SimpleStringProperty(FechaUtil.textoDiasRestantes(celda.getValue().getFechaVencimiento())));
        colVencerEstado.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getEstado().toString()));

        colAsistenciaSocio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getSocio().getNombreCompleto()));
        colAsistenciaFecha.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.fecha(celda.getValue().getFecha())));
        colAsistenciaHora.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.hora(celda.getValue().getHoraEntrada())));

        tblPorMembresia.setPlaceholder(new Label("Sin datos para el reporte"));
        tblIngresos.setPlaceholder(new Label("Sin pagos registrados"));
        tblPorVencer.setPlaceholder(new Label("Sin membresías por vencer"));
        tblAsistencias.setPlaceholder(new Label("Sin asistencias registradas"));
    }

    @Override
    public void setRepository(GimnasioRepository repository) {
        this.repository = repository;
    }

    @Override
    public void cargarDatos() {
        if (repository == null) {
            return;
        }
        try {
            List<ReporteMembresia> porMembresia = repository.generarReportePorMembresia();
            List<ReporteIngresoMes> ingresos = repository.generarReporteIngresosPorMes();
            int dias = cmbDias.getValue() == null ? 30 : cmbDias.getValue();
            List<Socio> porVencer = repository.obtenerSociosPorVencer(dias);
            List<Asistencia> asistencias = repository.listarAsistencias();

            tblPorMembresia.setItems(FXCollections.observableArrayList(porMembresia));
            tblIngresos.setItems(FXCollections.observableArrayList(ingresos));
            tblPorVencer.setItems(FXCollections.observableArrayList(porVencer));
            tblAsistencias.setItems(FXCollections.observableArrayList(asistencias));

            int totalSocios = porMembresia.stream().mapToInt(ReporteMembresia::getCantidadSocios).sum();
            double ingresoMensual = porMembresia.stream()
                    .mapToDouble(ReporteMembresia::getIngresoMensualEstimado).sum();
            int totalPagos = ingresos.stream().mapToInt(ReporteIngresoMes::getCantidadPagos).sum();

            lblResumenGeneral.setText(totalSocios + " socios activos/inactivos  |  "
                    + totalPagos + " pagos registrados");
            lblTotalPorMembresia.setText("Total de socios: " + totalSocios
                    + "   |   Ingreso mensual estimado: " + Formato.moneda(ingresoMensual));
            lblTotalIngresos.setText("Total histórico recaudado: "
                    + Formato.moneda(repository.totalIngresosHistoricos()));
            lblTotalPorVencer.setText("Socios por vencer en los próximos " + dias + " días: " + porVencer.size());
            lblTotalAsistencias.setText("Asistencias registradas: " + asistencias.size());
        } catch (PersistenciaException e) {
            Alertas.error("Error al generar reportes",
                    "No se pudieron calcular los reportes.\n" + e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        cargarDatos();
    }
}
