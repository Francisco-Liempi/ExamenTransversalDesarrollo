package cl.artemuro.controller;

import cl.artemuro.model.AcabadoVinilo;
import cl.artemuro.model.Cliente;
import cl.artemuro.model.EstadoOrden;
import cl.artemuro.model.MaterialVinilo;
import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.Pintura;
import cl.artemuro.model.SuperficiePintura;
import cl.artemuro.model.Vinilo;
import cl.artemuro.model.exception.CodigoDuplicadoException;
import cl.artemuro.model.exception.LimiteSolicitudesException;
import cl.artemuro.model.exception.PersistenciaException;
import cl.artemuro.model.exception.ValidacionNegocioException;
import cl.artemuro.repository.ArteMuroRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria para registrar y editar solicitudes.
 * Interactúa exclusivamente con ArteMuroRepository.
 */
public class OrdenFormController {

    private static final String CSS_PATH = "/css/styles.css";

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtSectores;
    @FXML
    private ComboBox<EstadoOrden> cmbEstado;

    @FXML
    private ToggleGroup grupoTipo;
    @FXML
    private RadioButton rbPintura;
    @FXML
    private RadioButton rbVinilo;

    @FXML
    private VBox panelPintura;
    @FXML
    private TextField txtMetrosCuadrados;
    @FXML
    private ComboBox<SuperficiePintura> cmbSuperficie;

    @FXML
    private VBox panelVinilo;
    @FXML
    private ComboBox<MaterialVinilo> cmbMaterial;
    @FXML
    private ComboBox<AcabadoVinilo> cmbAcabado;

    @FXML
    private ToggleGroup grupoModoCliente;
    @FXML
    private RadioButton rbClienteExistente;
    @FXML
    private RadioButton rbClienteNuevo;
    @FXML
    private ComboBox<Cliente> cmbClientes;
    @FXML
    private Label lblContadorCliente;
    @FXML
    private GridPane panelNuevoCliente;
    @FXML
    private TextField txtClienteCodigo;
    @FXML
    private TextField txtClienteNombre;
    @FXML
    private TextField txtClienteCorreo;

    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardar;

    private ArteMuroRepository repository;
    private OrdenDecoracion ordenEnEdicion;
    private OrdenDecoracion ordenGuardada;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbEstado.getItems().setAll(EstadoOrden.values());
        cmbSuperficie.getItems().setAll(SuperficiePintura.values());
        cmbMaterial.getItems().setAll(MaterialVinilo.values());
        cmbAcabado.getItems().setAll(AcabadoVinilo.values());

        cmbSuperficie.getSelectionModel().selectFirst();
        cmbMaterial.getSelectionModel().selectFirst();
        cmbAcabado.getSelectionModel().selectFirst();

        grupoTipo.selectedToggleProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo());
        grupoModoCliente.selectedToggleProperty().addListener((obs, anterior, nuevo) -> actualizarCamposModoCliente());
        cmbClientes.valueProperty().addListener((obs, anterior, actual) -> actualizarContadorCliente());

        actualizarCamposPorTipo();
        actualizarCamposModoCliente();
    }

    /**
     * Inicializa el formulario en modo creación o edición precargada.
     */
    public void inicializarDatos(ArteMuroRepository repository, OrdenDecoracion ordenEnEdicion) {
        this.repository = repository;
        this.ordenEnEdicion = ordenEnEdicion;
        cmbClientes.setItems(repository.getClientesObservable());

        if (ordenEnEdicion == null) {
            lblTituloFormulario.setText("Registrar Nueva Solicitud");
            txtCodigo.setEditable(true);
            txtCodigo.setDisable(false);
            cmbEstado.setValue(EstadoOrden.PENDIENTE);
            cmbEstado.setDisable(true); // Toda solicitud nueva inicia en Pendiente
            if (!cmbClientes.getItems().isEmpty()) {
                cmbClientes.getSelectionModel().selectFirst();
            }
        } else {
            lblTituloFormulario.setText("Editar Solicitud " + ordenEnEdicion.getCodigo());
            cargarOrdenParaEdicion(ordenEnEdicion);
        }
        actualizarContadorCliente();
    }

    private void cargarOrdenParaEdicion(OrdenDecoracion orden) {
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true); // Código inmutable tras el registro

        txtDescripcion.setText(orden.getDescripcion());
        txtSectores.setText(String.valueOf(orden.getCantidadSectores()));
        cmbEstado.setValue(orden.getEstado());
        cmbEstado.setDisable(false);

        if (orden instanceof Pintura pintura) {
            rbPintura.setSelected(true);
            txtMetrosCuadrados.setText(String.valueOf(pintura.getMetrosCuadrados()));
            cmbSuperficie.setValue(pintura.getSuperficie());
        } else if (orden instanceof Vinilo vinilo) {
            rbVinilo.setSelected(true);
            cmbMaterial.setValue(vinilo.getMaterial());
            cmbAcabado.setValue(vinilo.getAcabado());
        }
        actualizarCamposPorTipo();

        rbClienteExistente.setSelected(true);
        cmbClientes.setValue(orden.getCliente());
        actualizarCamposModoCliente();
    }

    /**
     * Habilita exclusivamente los campos del tipo elegido y deshabilita el resto.
     */
    private void actualizarCamposPorTipo() {
        boolean esPintura = rbPintura.isSelected();
        panelPintura.setDisable(!esPintura);
        panelVinilo.setDisable(esPintura);
    }

    private void actualizarCamposModoCliente() {
        boolean usarExistente = rbClienteExistente.isSelected();
        cmbClientes.setDisable(!usarExistente);
        panelNuevoCliente.setDisable(usarExistente);
        actualizarContadorCliente();
    }

    private void actualizarContadorCliente() {
        if (repository == null || lblContadorCliente == null) {
            return;
        }
        if (!rbClienteExistente.isSelected()) {
            lblContadorCliente.setText("Nuevo cliente: iniciará con 1 / 5 solicitudes permitidas.");
            return;
        }
        Cliente seleccionado = cmbClientes.getValue();
        if (seleccionado == null) {
            lblContadorCliente.setText("Solicitudes registradas para este cliente: 0 / 5.");
            return;
        }
        int cantidad = repository.buscar(seleccionado).size();
        lblContadorCliente.setText("Solicitudes registradas para " + seleccionado.getNombre()
                + ": " + cantidad + " / " + ArteMuroRepository.MAX_SOLICITUDES_POR_CLIENTE + ".");
    }

    @FXML
    private void handleGuardar() {
        try {
            int sectores = parsearEntero(txtSectores.getText(), "La cantidad de sectores debe ser un número entero.");
            Cliente clienteSeleccionado = resolverCliente();
            String codigo = ordenEnEdicion != null ? ordenEnEdicion.getCodigo() : txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            EstadoOrden estado = ordenEnEdicion != null ? cmbEstado.getValue() : EstadoOrden.PENDIENTE;
            Integer idExistente = ordenEnEdicion != null ? ordenEnEdicion.getId() : null;

            OrdenDecoracion orden = construirOrdenSegunTipoHabilitado(
                    idExistente, codigo, descripcion, sectores, estado, clienteSeleccionado);

            if (ordenEnEdicion == null) {
                ordenGuardada = repository.registrarOrden(orden);
            } else {
                Integer clienteAnteriorId = ordenEnEdicion.getCliente().getId();
                repository.actualizarOrden(orden, clienteAnteriorId);
                ordenGuardada = orden;
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (CodigoDuplicadoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código duplicado", e.getMessage());
        } catch (LimiteSolicitudesException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Límite alcanzado", e.getMessage());
        } catch (ValidacionNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    /**
     * Construye la orden correspondiente leyendo únicamente los campos habilitados.
     */
    private OrdenDecoracion construirOrdenSegunTipoHabilitado(
            Integer id,
            String codigo,
            String descripcion,
            int sectores,
            EstadoOrden estado,
            Cliente cliente) throws ValidacionNegocioException {
        if (rbPintura.isSelected()) {
            int metros = parsearEntero(txtMetrosCuadrados.getText(),
                    "Los metros cuadrados deben ser un número entero válido.");
            SuperficiePintura superficie = cmbSuperficie.getValue();
            return new Pintura(id, codigo, descripcion, sectores, estado, cliente, metros, superficie);
        }
        MaterialVinilo material = cmbMaterial.getValue();
        AcabadoVinilo acabado = cmbAcabado.getValue();
        return new Vinilo(id, codigo, descripcion, sectores, estado, cliente, material, acabado);
    }

    private Cliente resolverCliente() throws ValidacionNegocioException {
        if (rbClienteExistente.isSelected()) {
            Cliente seleccionado = cmbClientes.getValue();
            if (seleccionado == null) {
                throw new ValidacionNegocioException("Debe seleccionar un cliente existente o registrar uno nuevo.");
            }
            return seleccionado;
        }
        return new Cliente(
                txtClienteCodigo.getText(),
                txtClienteNombre.getText(),
                txtClienteCorreo.getText());
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionNegocioException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionNegocioException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionNegocioException(mensajeError);
        }
    }

    @FXML
    private void handleCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public OrdenDecoracion getOrdenGuardada() {
        return ordenGuardada;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (btnGuardar.getScene() != null) {
            alert.initOwner(btnGuardar.getScene().getWindow());
            alert.getDialogPane().getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());
        }
        alert.showAndWait();
    }
}
