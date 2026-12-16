package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.FechaUtil;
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
 * Controlador de la vista de socios: tabla, filtro dinámico y acciones CRUD.
 */
public class SociosController implements RepositoryAware, Cargable {

    @FXML
    private TableView<Socio> tblSocios;
    @FXML
    private TableColumn<Socio, String> colRut;
    @FXML
    private TableColumn<Socio, String> colNombre;
    @FXML
    private TableColumn<Socio, String> colEmail;
    @FXML
    private TableColumn<Socio, String> colTelefono;
    @FXML
    private TableColumn<Socio, String> colMembresia;
    @FXML
    private TableColumn<Socio, String> colInicio;
    @FXML
    private TableColumn<Socio, String> colVence;
    @FXML
    private TableColumn<Socio, String> colEstado;
    @FXML
    private TableColumn<Socio, String> colMonto;
    @FXML
    private TextField txtBuscar;
    @FXML
    private Label lblConteo;

    private final ObservableList<Socio> datos = FXCollections.observableArrayList();
    private final FilteredList<Socio> filtrados = new FilteredList<>(datos, socio -> true);
    private final SortedList<Socio> ordenados = new SortedList<>(filtrados);
    private GimnasioRepository repository;

    @FXML
    private void initialize() {
        ordenados.comparatorProperty().bind(tblSocios.comparatorProperty());
        tblSocios.setItems(ordenados);
        tblSocios.setPlaceholder(new Label("No hay socios registrados"));
        tblSocios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colRut.setCellValueFactory(celda -> new SimpleStringProperty(Formato.rut(celda.getValue().getRut())));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreCompleto()));
        colEmail.setCellValueFactory(celda -> new SimpleStringProperty(valorSeguro(celda.getValue().getEmail())));
        colTelefono.setCellValueFactory(celda -> new SimpleStringProperty(valorSeguro(celda.getValue().getTelefono())));
        colMembresia.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getMembresia().getNombre()));
        colInicio.setCellValueFactory(celda -> new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaInicio())));
        colVence.setCellValueFactory(celda -> new SimpleStringProperty(Formato.fecha(celda.getValue().getFechaVencimiento())));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getEstado().toString()));
        colMonto.setCellValueFactory(celda -> new SimpleStringProperty(
                Formato.moneda(celda.getValue().getMembresia().calcularPrecioFinal())));

        configurarBadgeEstado();
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro(nuevo));
        tblSocios.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tblSocios.getSelectionModel().getSelectedItem() != null) {
                editarSocio();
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
                    case "Activo" -> badge.getStyleClass().add("badge-activo");
                    case "Inactivo" -> badge.getStyleClass().add("badge-inactivo");
                    case "Suspendido" -> badge.getStyleClass().add("badge-suspendido");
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
            datos.setAll(repository.listarSocios());
            aplicarFiltro(txtBuscar.getText());
            actualizarConteo();
        } catch (PersistenciaException e) {
            Alertas.error("Error al cargar socios",
                    "No se pudo obtener la lista de socios.\n" + e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(socio -> {
            if (criterio.isEmpty()) {
                return true;
            }
            return contiene(socio.getRut(), criterio)
                    || contiene(socio.getNombreCompleto(), criterio)
                    || contiene(socio.getEmail(), criterio)
                    || contiene(socio.getTelefono(), criterio)
                    || contiene(socio.getMembresia().getNombre(), criterio)
                    || contiene(socio.getEstado().toString(), criterio);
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
        lblConteo.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " socios");
    }

    @FXML
    private void nuevoSocio() {
        abrirFormulario(null);
    }

    @FXML
    private void editarSocio() {
        Socio socio = tblSocios.getSelectionModel().getSelectedItem();
        if (socio == null) {
            Alertas.advertencia("Selecciona un socio", "Debes seleccionar un socio de la tabla para editarlo.");
            return;
        }
        abrirFormulario(socio);
    }

    @FXML
    private void eliminarSocio() {
        Socio socio = tblSocios.getSelectionModel().getSelectedItem();
        if (socio == null) {
            Alertas.advertencia("Selecciona un socio", "Debes seleccionar un socio de la tabla para eliminarlo.");
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar socio",
                "¿Eliminar a " + socio.getNombreCompleto() + "?\n\n"
                        + "También se eliminarán sus pagos y asistencias registrados.");
        if (!confirmado) {
            return;
        }
        try {
            if (repository.eliminarSocio(socio.getId())) {
                cargarDatos();
                Alertas.info("Socio eliminado", "El socio se eliminó correctamente.");
            } else {
                Alertas.error("No se pudo eliminar", "El socio no existe o ya fue eliminado.");
            }
        } catch (PersistenciaException e) {
            Alertas.error("Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void registrarAsistencia() {
        Socio socio = tblSocios.getSelectionModel().getSelectedItem();
        if (socio == null) {
            Alertas.advertencia("Selecciona un socio", "Debes seleccionar un socio para registrar su asistencia.");
            return;
        }
        if (!socio.isActivo()) {
            Alertas.advertencia("Socio no activo",
                    "Solo se puede registrar asistencia a socios activos.\n"
                            + "Estado actual: " + socio.getEstado() + ".");
            return;
        }
        try {
            repository.registrarAsistencia(socio);
            Alertas.info("Asistencia registrada",
                    "Se registró la asistencia de " + socio.getNombreCompleto() + ".");
        } catch (PersistenciaException e) {
            Alertas.error("Error al registrar asistencia", e.getMessage());
        }
    }

    private void abrirFormulario(Socio socio) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/socio-form.fxml"));
            Parent root = loader.load();

            SocioFormController controlador = loader.getController();
            controlador.setRepository(repository);
            controlador.setSocio(socio);
            controlador.setOnSaved(this::cargarDatos);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblSocios.getScene().getWindow());
            stage.setTitle(socio == null ? "Nuevo socio" : "Editar socio");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            Alertas.error("Error al abrir formulario", e.getMessage());
        }
    }
}
