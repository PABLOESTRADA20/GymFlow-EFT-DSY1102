package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.model.EstadoSocio;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.Period;

/**
 * Controlador del formulario para crear y editar socios.
 */
public class SocioFormController {

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private Label lblError;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombres;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;
    @FXML
    private DatePicker dpFechaNacimiento;
    @FXML
    private ComboBox<Membresia> cmbMembresia;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private ComboBox<EstadoSocio> cmbEstado;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private GimnasioRepository repository;
    private Socio socioEditado;
    private Runnable onSaved;

    @FXML
    private void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoSocio.values()));
        cmbEstado.setValue(EstadoSocio.ACTIVO);
        dpFechaInicio.setValue(LocalDate.now());
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);

        cmbMembresia.setConverter(new StringConverter<>() {
            @Override
            public String toString(Membresia membresia) {
                return membresia == null ? "" : membresia.getNombre() + " - " + Formato.moneda(membresia.calcularPrecioFinal());
            }

            @Override
            public Membresia fromString(String texto) {
                return null;
            }
        });
    }

    public void setRepository(GimnasioRepository repository) {
        this.repository = repository;
        try {
            cmbMembresia.setItems(FXCollections.observableArrayList(repository.listarMembresias()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar las membresías: " + e.getMessage());
        }
    }

    public void setSocio(Socio socio) {
        this.socioEditado = socio;
        if (socio == null) {
            lblTituloFormulario.setText("Nuevo socio");
            return;
        }
        lblTituloFormulario.setText("Editar socio");
        txtRut.setText(Formato.rut(socio.getRut()));
        txtNombres.setText(socio.getNombres());
        txtApellidos.setText(socio.getApellidos());
        txtEmail.setText(socio.getEmail());
        txtTelefono.setText(socio.getTelefono());
        dpFechaNacimiento.setValue(socio.getFechaNacimiento());
        dpFechaInicio.setValue(socio.getFechaInicio());
        cmbEstado.setValue(socio.getEstado());

        cmbMembresia.getItems().stream()
                .filter(membresia -> membresia.getId() == socio.getMembresia().getId())
                .findFirst()
                .ifPresent(cmbMembresia::setValue);
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void guardar() {
        try {
            String rut = Validador.validarRut(txtRut.getText());
            String nombres = Validador.validarNombre(txtNombres.getText(), "nombres");
            String apellidos = Validador.validarNombre(txtApellidos.getText(), "apellidos");
            String email = Validador.validarEmail(txtEmail.getText());
            String telefono = Validador.validarTelefono(txtTelefono.getText());
            Validador.validarFechaNacimiento(dpFechaNacimiento.getValue());
            if (dpFechaNacimiento.getValue() != null) {
                int edad = Period.between(dpFechaNacimiento.getValue(), LocalDate.now()).getYears();
                Validador.validarRango(edad, 14, 120, "edad del socio");
            }

            Membresia membresia = cmbMembresia.getValue();
            if (membresia == null) {
                throw new ValidacionException("Debes seleccionar una membresía.");
            }
            Validador.validarFechaNoFutura(dpFechaInicio.getValue(), "fecha de inicio");

            EstadoSocio estado = cmbEstado.getValue();
            if (estado == null) {
                throw new ValidacionException("Debes seleccionar un estado.");
            }

            Integer id = socioEditado == null ? null : socioEditado.getId();
            if (repository.existeRutSocio(rut, id)) {
                throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
            }

            Socio socio = new Socio(
                    id == null ? 0 : id,
                    rut,
                    nombres,
                    apellidos,
                    email,
                    telefono,
                    dpFechaNacimiento.getValue(),
                    membresia,
                    dpFechaInicio.getValue(),
                    estado
            );

            if (id == null) {
                repository.insertarSocio(socio);
            } else if (!repository.actualizarSocio(socio)) {
                throw new PersistenciaException("El socio no existe o no se pudo actualizar.");
            }

            if (onSaved != null) {
                onSaved.run();
            }
            cerrar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}
