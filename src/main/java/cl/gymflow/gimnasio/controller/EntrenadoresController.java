package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Entrenador;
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
 * Controlador de la vista de entrenadores.
 */
public class EntrenadoresController implements RepositoryAware, Cargable {

    @FXML
    private TableView<Entrenador> tblEntrenadores;
    @FXML
    private TableColumn<Entrenador, String> colRut;
    @FXML
    private TableColumn<Entrenador, String> colNombre;
    @FXML
    private TableColumn<Entrenador, String> colEspecialidad;
    @FXML
    private TableColumn<Entrenador, String> colEmail;
    @FXML
    private TableColumn<Entrenador, String> colTelefono;
    @FXML
    private TextField txtBuscar;
    @FXML
    private Label lblConteo;

    private final ObservableList<Entrenador> datos = FXCollections.observableArrayList();
    private final FilteredList<Entrenador> filtrados = new FilteredList<>(datos, entrenador -> true);
    private final SortedList<Entrenador> ordenados = new SortedList<>(filtrados);
    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        ordenados.comparatorProperty().bind(tblEntrenadores.comparatorProperty());
        tblEntrenadores.setItems(ordenados);
        tblEntrenadores.setPlaceholder(new Label("No hay entrenadores registrados"));
        tblEntrenadores.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colRut.setCellValueFactory(celda -> new SimpleStringProperty(Formato.rut(celda.getValue().getRut())));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreCompleto()));
        colEspecialidad.setCellValueFactory(celda ->
                new SimpleStringProperty(valorSeguro(celda.getValue().getEspecialidad())));
        colEmail.setCellValueFactory(celda -> new SimpleStringProperty(valorSeguro(celda.getValue().getEmail())));
        colTelefono.setCellValueFactory(celda -> new SimpleStringProperty(valorSeguro(celda.getValue().getTelefono())));

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro(nuevo));
        tblEntrenadores.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tblEntrenadores.getSelectionModel().getSelectedItem() != null) {
                editarEntrenador();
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
            datos.setAll(repository.listarEntrenadores());
            aplicarFiltro(txtBuscar.getText());
            actualizarConteo();
        } catch (PersistenciaException e) {
            Alertas.error("Error al cargar entrenadores",
                    "No se pudo obtener la lista de entrenadores.\n" + e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(entrenador -> {
            if (criterio.isEmpty()) {
                return true;
            }
            return contiene(entrenador.getRut(), criterio)
                    || contiene(entrenador.getNombreCompleto(), criterio)
                    || contiene(entrenador.getEspecialidad(), criterio)
                    || contiene(entrenador.getEmail(), criterio);
        });
        actualizarConteo();
    }

    private boolean contiene(String valor, String criterio) {
        return valor != null && valor.toLowerCase().contains(criterio);
    }

    private String valorSeguro(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    private void actualizarConteo() {
        lblConteo.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " entrenadores");
    }

    @FXML
    private void nuevoEntrenador() {
        abrirFormulario(null);
    }

    @FXML
    private void editarEntrenador() {
        Entrenador entrenador = tblEntrenadores.getSelectionModel().getSelectedItem();
        if (entrenador == null) {
            Alertas.advertencia("Selecciona un entrenador",
                    "Debes seleccionar un entrenador de la tabla para editarlo.");
            return;
        }
        abrirFormulario(entrenador);
    }

    @FXML
    private void eliminarEntrenador() {
        Entrenador entrenador = tblEntrenadores.getSelectionModel().getSelectedItem();
        if (entrenador == null) {
            Alertas.advertencia("Selecciona un entrenador",
                    "Debes seleccionar un entrenador de la tabla para eliminarlo.");
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar entrenador",
                "¿Eliminar a " + entrenador.getNombreCompleto() + "?");
        if (!confirmado) {
            return;
        }
        try {
            if (repository.eliminarEntrenador(entrenador.getId())) {
                cargarDatos();
                Alertas.info("Entrenador eliminado", "El entrenador se eliminó correctamente.");
            } else {
                Alertas.error("No se pudo eliminar", "El entrenador no existe o ya fue eliminado.");
            }
        } catch (PersistenciaException e) {
            Alertas.error("Error al eliminar", e.getMessage());
        }
    }

    private void abrirFormulario(Entrenador entrenador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/entrenador-form.fxml"));
            Parent root = loader.load();

            EntrenadorFormController controlador = loader.getController();
            controlador.setRepository(repository);
            controlador.setEntrenador(entrenador);
            controlador.setOnSaved(this::cargarDatos);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblEntrenadores.getScene().getWindow());
            stage.setTitle(entrenador == null ? "Nuevo entrenador" : "Editar entrenador");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            Alertas.error("Error al abrir formulario", e.getMessage());
        }
    }
}
