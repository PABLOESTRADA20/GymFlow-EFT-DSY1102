package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.MetodoPago;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.Alertas;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador del formulario de pagos.
 */
public class PagoFormController {

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private Label lblError;
    @FXML
    private ComboBox<Socio> cmbSocio;
    @FXML
    private TextField txtMonto;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private ComboBox<MetodoPago> cmbMetodo;
    @FXML
    private ComboBox<EstadoPago> cmbEstado;

    private GimnasioRepository repository;
    private Pago pagoEditado;
    private Runnable onSaved;

    @FXML
    private void initialize() {
        cmbMetodo.setItems(FXCollections.observableArrayList(MetodoPago.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPago.values()));
        cmbMetodo.setValue(MetodoPago.EFECTIVO);
        cmbEstado.setValue(EstadoPago.PAGADO);
        dpFecha.setValue(LocalDate.now());
        lblError.setVisible(false);
        lblError.setManaged(false);

        cmbSocio.setConverter(new StringConverter<>() {
            @Override
            public String toString(Socio socio) {
                return socio == null ? "" : socio.getNombreCompleto() + " (" + Formato.rut(socio.getRut()) + ")";
            }

            @Override
            public Socio fromString(String texto) {
                return null;
            }
        });

        cmbSocio.valueProperty().addListener((observable, anterior, nuevo) -> {
            if (nuevo != null && pagoEditado == null && (txtMonto.getText() == null || txtMonto.getText().isBlank())) {
                txtMonto.setText(String.valueOf(nuevo.getMembresia().calcularPrecioFinal()));
            }
        });
    }

    public void setRepository(GimnasioRepository repository) {
        this.repository = repository;
    }

    public void setSocios(List<Socio> socios) {
        cmbSocio.setItems(FXCollections.observableArrayList(socios));
    }

    public void setPago(Pago pago) {
        this.pagoEditado = pago;
        if (pago == null) {
            lblTituloFormulario.setText("Nuevo pago");
            return;
        }
        lblTituloFormulario.setText("Editar pago");
        cmbSocio.getItems().stream()
                .filter(socio -> socio.getId() == pago.getSocio().getId())
                .findFirst()
                .ifPresent(cmbSocio::setValue);
        txtMonto.setText(String.valueOf(pago.getMonto()));
        dpFecha.setValue(pago.getFechaPago());
        cmbMetodo.setValue(pago.getMetodoPago());
        cmbEstado.setValue(pago.getEstado());
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void guardar() {
        try {
            Socio socio = cmbSocio.getValue();
            if (socio == null) {
                throw new ValidacionException("Debes seleccionar un socio.");
            }
            double monto = Validador.parseMonto(txtMonto.getText(), "monto");
            Validador.validarFechaNoFutura(dpFecha.getValue(), "fecha de pago");

            MetodoPago metodo = cmbMetodo.getValue();
            if (metodo == null) {
                throw new ValidacionException("Debes seleccionar un método de pago.");
            }
            EstadoPago estado = cmbEstado.getValue();
            if (estado == null) {
                throw new ValidacionException("Debes seleccionar un estado del pago.");
            }

            Integer id = pagoEditado == null ? null : pagoEditado.getId();
            Pago pago = new Pago(
                    id == null ? 0 : id,
                    socio,
                    monto,
                    dpFecha.getValue(),
                    metodo,
                    estado
            );

            if (id == null) {
                repository.insertarPago(pago);
            } else if (!repository.actualizarPago(pago)) {
                throw new PersistenciaException("El pago no existe o no se pudo actualizar.");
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
        ((Stage) txtMonto.getScene().getWindow()).close();
    }
}
