package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MembresiaFactory;
import cl.gymflow.gimnasio.model.TipoMembresia;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario de membresías.
 */
public class MembresiaFormController {

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private Label lblError;
    @FXML
    private ComboBox<TipoMembresia> cmbTipo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPrecio;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private Label lblPreview;

    private GimnasioRepository repository;
    private Membresia membresiaEditada;
    private Runnable onSaved;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoMembresia.values()));
        cmbTipo.setValue(TipoMembresia.MENSUAL);
        lblError.setVisible(false);
        lblError.setManaged(false);
        lblPreview.setText("—");

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> actualizarPreview());
        txtPrecio.textProperty().addListener((observable, anterior, nuevo) -> actualizarPreview());
    }

    public void setRepository(GimnasioRepository repository) {
        this.repository = repository;
    }

    public void setMembresia(Membresia membresia) {
        this.membresiaEditada = membresia;
        if (membresia == null) {
            lblTituloFormulario.setText("Nueva membresía");
            return;
        }
        lblTituloFormulario.setText("Editar membresía");
        cmbTipo.setValue(membresia.getTipo());
        txtNombre.setText(membresia.getNombre());
        txtPrecio.setText(String.valueOf(membresia.getPrecioBase()));
        txtDescripcion.setText(membresia.getDescripcion());
        actualizarPreview();
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void guardar() {
        try {
            TipoMembresia tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new ValidacionException("Debes seleccionar un tipo de membresía.");
            }
            String nombre = Validador.requerido(txtNombre.getText(), "nombre");
            Validador.validarLongitud(nombre, "nombre", 80);
            double precio = Validador.parseMonto(txtPrecio.getText(), "precio base");
            Validador.validarRango(precio, 1_000, 100_000_000, "precio base");
            String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
            Validador.validarLongitud(descripcion, "descripción", 255);

            Integer id = membresiaEditada == null ? null : membresiaEditada.getId();
            Membresia membresia = MembresiaFactory.crear(
                    id == null ? 0 : id,
                    tipo,
                    nombre,
                    precio,
                    descripcion
            );

            if (id == null) {
                repository.insertarMembresia(membresia);
            } else if (!repository.actualizarMembresia(membresia)) {
                throw new PersistenciaException("La membresía no existe o no se pudo actualizar.");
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

    private void actualizarPreview() {
        TipoMembresia tipo = cmbTipo.getValue();
        if (tipo == null) {
            lblPreview.setText("—");
            return;
        }
        try {
            double precio = Validador.parseMonto(txtPrecio.getText(), "precio base");
            Membresia temporal = MembresiaFactory.crear(0, tipo, "Vista previa", precio, "");
            lblPreview.setText("Duración: " + temporal.getDuracionDias()
                    + " días  |  Precio final: " + Formato.moneda(temporal.calcularPrecioFinal())
                    + "  |  Equivalente mensual: " + Formato.moneda(temporal.getPrecioMensualEquivalente()));
        } catch (ValidacionException e) {
            lblPreview.setText("Ingresa un precio válido para ver la vista previa.");
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
