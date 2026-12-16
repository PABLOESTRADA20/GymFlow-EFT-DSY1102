package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la vista de pagos.
 */
public class PagosController implements RepositoryAware, Cargable {

    @FXML
    private TableView<Pago> tblPagos;
    @FXML
    private TableColumn<Pago, String> colId;
    @FXML
    private TableColumn<Pago, String> colSocio;
    @FXML
    private TableColumn<Pago, String> colMonto;
    @FXML
    private TableColumn<Pago, String> colFecha;
    @FXML
    private TableColumn<Pago, String> colMetodo;
    @FXML
    private TableColumn<Pago, String> colEstado;
    @FXML
    private TextField txtBuscar;
    @FXML
    private Label lblConteo;

    private final ObservableList<Pago> datos = FXCollections.observableArrayList();
    private final FilteredList<Pago> filtrados = new FilteredList<>(datos, pago -> true);
    private final SortedList<Pago> ordenados = new SortedList<>(filtrados);
    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        ordenados.comparatorProperty().bind(tblPagos.comparatorProperty());
        tblPagos.setItems(ordenados);
        tblPagos.setPlaceholder(new Label("No hay pagos registrados"));
        tblPagos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colId.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getId())));
        colSocio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getSocio().getNombreCompleto()));
        colMonto.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().getMonto())));
        colFecha.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaPago())));
        colMetodo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getMetodoPago().toString()));
        colEstado.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getEstado().toString()));

        configurarBadgeEstado();
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro(nuevo));
        tblPagos.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tblPagos.getSelectionModel().getSelectedItem() != null) {
                editarPago();
            }
        });
    }

    private void configurarBadgeEstado() {
        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean vacio) {
                super.updateItem(item, vacio);
                if (vacio || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().add("badge");
                switch (item) {
                    case "Pagado" -> badge.getStyleClass().add("badge-pagado");
                    case "Pendiente" -> badge.getStyleClass().add("badge-pendiente");
                    case "Anulado" -> badge.getStyleClass().add("badge-anulado");
                    default -> badge.getStyleClass().add("badge-neutro");
                }
                setGraphic(badge);
                setText(null);
            }
        });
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
            datos.setAll(repository.listarPagos());
            aplicarFiltro(txtBuscar.getText());
            actualizarConteo();
        } catch (PersistenciaException e) {
            Alertas.error("Error al cargar pagos",
                    "No se pudo obtener la lista de pagos.\n" + e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(pago -> {
            if (criterio.isEmpty()) {
                return true;
            }
            return pago.getSocio().getNombreCompleto().toLowerCase().contains(criterio)
                    || pago.getSocio().getRut().toLowerCase().contains(criterio)
                    || pago.getMetodoPago().toString().toLowerCase().contains(criterio)
                    || pago.getEstado().toString().toLowerCase().contains(criterio);
        });
        actualizarConteo();
    }

    private void actualizarConteo() {
        lblConteo.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " pagos");
    }

    @FXML
    private void nuevoPago() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPago() {
        Pago pago = tblPagos.getSelectionModel().getSelectedItem();
        if (pago == null) {
            Alertas.advertencia("Selecciona un pago", "Debes seleccionar un pago de la tabla para editarlo.");
            return;
        }
        abrirFormulario(pago);
    }

    @FXML
    private void eliminarPago() {
        Pago pago = tblPagos.getSelectionModel().getSelectedItem();
        if (pago == null) {
            Alertas.advertencia("Selecciona un pago", "Debes seleccionar un pago de la tabla para eliminarlo.");
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar pago",
                "¿Eliminar el pago #" + pago.getId() + " de " + pago.getSocio().getNombreCompleto() + "?");
        if (!confirmado) {
            return;
        }
        try {
            if (repository.eliminarPago(pago.getId())) {
                cargarDatos();
                Alertas.info("Pago eliminado", "El pago se eliminó correctamente.");
            } else {
                Alertas.error("No se pudo eliminar", "El pago no existe o ya fue eliminado.");
            }
        } catch (PersistenciaException e) {
            Alertas.error("Error al eliminar", e.getMessage());
        }
    }

    private void abrirFormulario(Pago pago) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/pago-form.fxml"));
            Parent root = loader.load();

            PagoFormController controlador = loader.getController();
            controlador.setRepository(repository);
            controlador.setSocios(repository.listarSocios());
            controlador.setPago(pago);
            controlador.setOnSaved(this::cargarDatos);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblPagos.getScene().getWindow());
            stage.setTitle(pago == null ? "Nuevo pago" : "Editar pago");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            Alertas.error("Error al abrir formulario", e.getMessage());
        }
    }
}
