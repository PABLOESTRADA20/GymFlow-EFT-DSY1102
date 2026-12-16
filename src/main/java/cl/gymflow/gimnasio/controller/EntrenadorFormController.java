package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.model.Entrenador;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario de entrenadores.
 */
public class EntrenadorFormController {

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
    private TextField txtEspecialidad;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;

    private GimnasioRepository repository;
    private Entrenador entrenadorEditado;
    private Runnable onSaved;

    @FXML
    private void initialize() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    public void setRepository(GimnasioRepository repository) {
        this.repository = repository;
    }

    public void setEntrenador(Entrenador entrenador) {
        this.entrenadorEditado = entrenador;
        if (entrenador == null) {
            lblTituloFormulario.setText("Nuevo entrenador");
            return;
        }
        lblTituloFormulario.setText("Editar entrenador");
        txtRut.setText(Formato.rut(entrenador.getRut()));
        txtNombres.setText(entrenador.getNombres());
        txtApellidos.setText(entrenador.getApellidos());
        txtEspecialidad.setText(entrenador.getEspecialidad());
        txtEmail.setText(entrenador.getEmail());
        txtTelefono.setText(entrenador.getTelefono());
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
            String especialidad = txtEspecialidad.getText() == null ? "" : txtEspecialidad.getText().trim();
            Validador.validarLongitud(especialidad, "especialidad", 80);
            String email = Validador.validarEmail(txtEmail.getText());
            String telefono = Validador.validarTelefono(txtTelefono.getText());

            Integer id = entrenadorEditado == null ? null : entrenadorEditado.getId();
            if (repository.existeRutEntrenador(rut, id)) {
                throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
            }

            Entrenador entrenador = new Entrenador(
                    id == null ? 0 : id,
                    rut,
                    nombres,
                    apellidos,
                    email,
                    telefono,
                    especialidad
            );

            if (id == null) {
                repository.insertarEntrenador(entrenador);
            } else if (!repository.actualizarEntrenador(entrenador)) {
                throw new PersistenciaException("El entrenador no existe o no se pudo actualizar.");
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
