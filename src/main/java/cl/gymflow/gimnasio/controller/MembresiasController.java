package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Membresia;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la vista de membresías.
 */
public class MembresiasController implements RepositoryAware, Cargable {

    @FXML
    private TableView<Membresia> tblMembresias;
    @FXML
    private TableColumn<Membresia, String> colTipo;
    @FXML
    private TableColumn<Membresia, String> colNombre;
    @FXML
    private TableColumn<Membresia, String> colPrecioBase;
    @FXML
    private TableColumn<Membresia, String> colDuracion;
    @FXML
    private TableColumn<Membresia, String> colPrecioFinal;
    @FXML
    private TableColumn<Membresia, String> colBeneficios;
    @FXML
    private TextField txtBuscar;
    @FXML
    private Label lblConteo;

    private final ObservableList<Membresia> datos = FXCollections.observableArrayList();
    private final FilteredList<Membresia> filtrados = new FilteredList<>(datos, membresia -> true);
    private final SortedList<Membresia> ordenados = new SortedList<>(filtrados);
    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        ordenados.comparatorProperty().bind(tblMembresias.comparatorProperty());
        tblMembresias.setItems(ordenados);
        tblMembresias.setPlaceholder(new Label("No hay membresías registradas"));
        tblMembresias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipo().toString()));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombre()));
        colPrecioBase.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().getPrecioBase())));
        colDuracion.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getDuracionDias() + " días"));
        colPrecioFinal.setCellValueFactory(celda ->
                new SimpleStringProperty(Formato.moneda(celda.getValue().calcularPrecioFinal())));
        colBeneficios.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getBeneficios()));

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro(nuevo));
        tblMembresias.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tblMembresias.getSelectionModel().getSelectedItem() != null) {
                editarMembresia();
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
            datos.setAll(repository.listarMembresias());
            aplicarFiltro(txtBuscar.getText());
            actualizarConteo();
        } catch (PersistenciaException e) {
            Alertas.error("Error al cargar membresías",
                    "No se pudo obtener la lista de membresías.\n" + e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(membresia -> {
            if (criterio.isEmpty()) {
                return true;
            }
            return membresia.getNombre().toLowerCase().contains(criterio)
                    || membresia.getTipo().toString().toLowerCase().contains(criterio)
                    || membresia.getBeneficios().toLowerCase().contains(criterio);
        });
        actualizarConteo();
    }

    private void actualizarConteo() {
        lblConteo.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " membresías");
    }

    @FXML
    private void nuevoMembresia() {
        abrirFormulario(null);
    }

    @FXML
    private void editarMembresia() {
        Membresia membresia = tblMembresias.getSelectionModel().getSelectedItem();
        if (membresia == null) {
            Alertas.advertencia("Selecciona una membresía",
                    "Debes seleccionar una membresía de la tabla para editarla.");
            return;
        }
        abrirFormulario(membresia);
    }

    @FXML
    private void eliminarMembresia() {
        Membresia membresia = tblMembresias.getSelectionModel().getSelectedItem();
        if (membresia == null) {
            Alertas.advertencia("Selecciona una membresía",
                    "Debes seleccionar una membresía de la tabla para eliminarla.");
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar membresía",
                "¿Eliminar el plan " + membresia.getNombre() + "?");
        if (!confirmado) {
            return;
        }
        try {
            if (repository.eliminarMembresia(membresia.getId())) {
                cargarDatos();
                Alertas.info("Membresía eliminada", "La membresía se eliminó correctamente.");
            } else {
                Alertas.error("No se pudo eliminar", "La membresía no existe o ya fue eliminada.");
            }
        } catch (PersistenciaException e) {
            Alertas.error("Error al eliminar", e.getMessage());
        }
    }

    private void abrirFormulario(Membresia membresia) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/membresia-form.fxml"));
            Parent root = loader.load();

            MembresiaFormController controlador = loader.getController();
            controlador.setRepository(repository);
            controlador.setMembresia(membresia);
            controlador.setOnSaved(this::cargarDatos);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblMembresias.getScene().getWindow());
            stage.setTitle(membresia == null ? "Nueva membresía" : "Editar membresía");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            Alertas.error("Error al abrir formulario", e.getMessage());
        }
    }
}
