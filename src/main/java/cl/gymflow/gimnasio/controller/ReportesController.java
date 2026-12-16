package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.dto.ReporteIngresoMes;
import cl.gymflow.gimnasio.dto.ReporteMembresia;
import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Asistencia;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.FechaUtil;
import cl.gymflow.gimnasio.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
    private TabPane tabReportes;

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

    /**
     * Exporta la tabla del reporte seleccionado a un archivo CSV separado por
     * punto y coma, con BOM UTF-8 para que Excel reconozca los acentos.
     */
    @FXML
    private void exportarCsv() {
        TableView<?> tabla = tablaActiva();
        if (tabla == null || tabla.getItems().isEmpty()) {
            Alertas.advertencia("Sin datos",
                    "El reporte seleccionado no tiene datos para exportar.");
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar reporte a CSV");
        selector.setInitialFileName(nombreReporteActivo() + ".csv");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo CSV (*.csv)", "*.csv"));

        Window ventana = tabReportes.getScene() == null
                ? null : tabReportes.getScene().getWindow();
        File destino = selector.showSaveDialog(ventana);
        if (destino == null) {
            return;
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(
                destino.toPath(), StandardCharsets.UTF_8)) {
            escritor.write('\uFEFF');
            escribirFila(escritor, tabla, -1);
            for (int fila = 0; fila < tabla.getItems().size(); fila++) {
                escribirFila(escritor, tabla, fila);
            }
            Alertas.info("Reporte exportado",
                    "El archivo se guardó correctamente en:\n" + destino.getAbsolutePath());
        } catch (IOException e) {
            Alertas.error("Error al exportar",
                    "No se pudo escribir el archivo CSV.\n" + e.getMessage());
        }
    }

    private TableView<?> tablaActiva() {
        return switch (tabReportes.getSelectionModel().getSelectedIndex()) {
            case 0 -> tblPorMembresia;
            case 1 -> tblIngresos;
            case 2 -> tblPorVencer;
            case 3 -> tblAsistencias;
            default -> null;
        };
    }

    private String nombreReporteActivo() {
        return switch (tabReportes.getSelectionModel().getSelectedIndex()) {
            case 0 -> "socios-por-membresia";
            case 1 -> "ingresos-por-mes";
            case 2 -> "membresias-por-vencer";
            case 3 -> "asistencias";
            default -> "reporte";
        };
    }

    private void escribirFila(BufferedWriter escritor, TableView<?> tabla, int fila)
            throws IOException {
        StringBuilder linea = new StringBuilder();
        for (int columna = 0; columna < tabla.getColumns().size(); columna++) {
            TableColumn<?, ?> col = tabla.getColumns().get(columna);
            Object valor = fila < 0 ? col.getText() : col.getCellData(fila);
            if (columna > 0) {
                linea.append(';');
            }
            linea.append(escaparCsv(valor == null ? "" : valor.toString()));
        }
        escritor.write(linea.toString());
        escritor.newLine();
    }

    /**
     * Protege los valores que contienen el separador, comillas o saltos de
     * línea para que el CSV se mantenga válido.
     */
    static String escaparCsv(String valor) {
        String texto = valor == null ? "" : valor;
        if (texto.contains(";") || texto.contains("\"")
                || texto.contains("\n") || texto.contains("\r")) {
            return '"' + texto.replace("\"", "\"\"") + '"';
        }
        return texto;
    }
}
