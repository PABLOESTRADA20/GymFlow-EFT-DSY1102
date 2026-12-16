package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.repository.RepositoryFactory;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de la ventana principal y de la navegación entre vistas.
 */
public class MainController {

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSubtitulo;
    @FXML
    private Label lblFecha;
    @FXML
    private StackPane contenido;
    @FXML
    private Button btnInicio;
    @FXML
    private Button btnSocios;
    @FXML
    private Button btnMembresias;
    @FXML
    private Button btnPagos;
    @FXML
    private Button btnEntrenadores;
    @FXML
    private Button btnReportes;

    private final GimnasioRepository repository = RepositoryFactory.crear();
    private List<Button> botonesNavegacion;

    @FXML
    private void initialize() {
        botonesNavegacion = List.of(btnInicio, btnSocios, btnMembresias,
                btnPagos, btnEntrenadores, btnReportes);
        lblFecha.setText(Formato.fechaLarga(LocalDate.now()));
        mostrarInicio();
    }

    @FXML
    private void mostrarInicio() {
        cargarVista("/fxml/dashboard-view.fxml", "Panel de control",
                "Resumen general del gimnasio", btnInicio);
    }

    @FXML
    private void mostrarSocios() {
        cargarVista("/fxml/socios-view.fxml", "Socios",
                "Administra los socios, sus membresías y asistencias", btnSocios);
    }

    @FXML
    private void mostrarMembresias() {
        cargarVista("/fxml/membresias-view.fxml", "Membresías",
                "Planes disponibles y precios del gimnasio", btnMembresias);
    }

    @FXML
    private void mostrarPagos() {
        cargarVista("/fxml/pagos-view.fxml", "Pagos",
                "Registro y control de ingresos", btnPagos);
    }

    @FXML
    private void mostrarEntrenadores() {
        cargarVista("/fxml/entrenadores-view.fxml", "Entrenadores",
                "Equipo profesional del gimnasio", btnEntrenadores);
    }

    @FXML
    private void mostrarReportes() {
        cargarVista("/fxml/reportes-view.fxml", "Reportes",
                "Indicadores y resúmenes para la toma de decisiones", btnReportes);
    }

    @FXML
    private void salir() {
        Platform.exit();
    }

    private void cargarVista(String ruta, String titulo, String subtitulo, Button botonActivo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Node vista = loader.load();

            Object controlador = loader.getController();
            if (controlador instanceof RepositoryAware aware) {
                aware.setRepository(repository);
            }
            if (controlador instanceof Cargable cargable) {
                cargable.cargarDatos();
            }

            contenido.getChildren().setAll(vista);
            lblTitulo.setText(titulo);
            lblSubtitulo.setText(subtitulo);

            for (Button boton : botonesNavegacion) {
                boton.getStyleClass().remove("nav-button-active");
            }
            if (!botonActivo.getStyleClass().contains("nav-button-active")) {
                botonActivo.getStyleClass().add("nav-button-active");
            }
        } catch (IOException e) {
            Alertas.error("Error al cargar la vista",
                    "No fue posible abrir la pantalla solicitada: " + e.getMessage());
        }
    }
}
