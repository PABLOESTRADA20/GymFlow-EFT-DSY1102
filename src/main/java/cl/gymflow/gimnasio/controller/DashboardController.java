package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.FechaUtil;
import cl.gymflow.gimnasio.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

/**
 * Controlador del panel de resumen.
 */
public class DashboardController implements RepositoryAware, Cargable {

    @FXML
    private Label lblTotalSocios;
    @FXML
    private Label lblSociosActivos;
    @FXML
    private Label lblIngresosMes;
    @FXML
    private Label lblPorVencer;

    @FXML
    private TableView<Socio> tblVencimientos;
    @FXML
    private TableColumn<Socio, String> colSocio;
    @FXML
    private TableColumn<Socio, String> colMembresia;
    @FXML
    private TableColumn<Socio, String> colVence;
    @FXML
    private TableColumn<Socio, String> colDias;

    @FXML
    private TableView<Pago> tblUltimosPagos;
    @FXML
    private TableColumn<Pago, String> colPagoSocio;
    @FXML
    private TableColumn<Pago, String> colPagoMonto;
    @FXML
    private TableColumn<Pago, String> colPagoFecha;

    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        colSocio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getNombreCompleto()));
        colMembresia.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getMembresia().getNombre()));
        colVence.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaVencimiento())));
        colDias.setCellValueFactory(celda ->
                new SimpleStringProperty(FechaUtil.textoDiasRestantes(celda.getValue().getFechaVencimiento())));

        colPagoSocio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getSocio().getNombreCompleto()));
        colPagoMonto.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().getMonto())));
        colPagoFecha.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaPago())));

        tblVencimientos.setPlaceholder(new Label("No hay membresías próximas a vencer"));
        tblUltimosPagos.setPlaceholder(new Label("No hay pagos registrados"));
        tblVencimientos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tblUltimosPagos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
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
            List<Socio> socios = repository.listarSocios();
            List<Pago> pagos = repository.listarPagos();

            long activos = socios.stream().filter(Socio::isActivo).count();
            double ingresosMes = pagos.stream()
                    .filter(pago -> pago.getEstado() == EstadoPago.PAGADO)
                    .filter(pago -> YearMonth.from(pago.getFechaPago()).equals(YearMonth.now()))
                    .mapToDouble(Pago::getMonto)
                    .sum();

            LocalDate hoy = LocalDate.now();
            List<Socio> porVencer = socios.stream()
                    .filter(Socio::isActivo)
                    .filter(socio -> {
                        LocalDate vencimiento = socio.getFechaVencimiento();
                        return vencimiento != null
                                && !vencimiento.isBefore(hoy)
                                && !vencimiento.isAfter(hoy.plusDays(30));
                    })
                    .sorted(Comparator.comparing(Socio::getFechaVencimiento))
                    .limit(8)
                    .toList();

            List<Pago> ultimosPagos = pagos.stream()
                    .sorted(Comparator.comparing(Pago::getFechaPago).reversed())
                    .limit(8)
                    .toList();

            lblTotalSocios.setText(String.valueOf(socios.size()));
            lblSociosActivos.setText(String.valueOf(activos));
            lblIngresosMes.setText(Formato.moneda(ingresosMes));
            lblPorVencer.setText(String.valueOf(porVencer.size()));

            tblVencimientos.setItems(FXCollections.observableArrayList(porVencer));
            tblUltimosPagos.setItems(FXCollections.observableArrayList(ultimosPagos));
        } catch (PersistenciaException e) {
            Alertas.error("Error de conexión",
                    "No se pudieron cargar los datos del panel.\n" + e.getMessage());
        }
    }
}
