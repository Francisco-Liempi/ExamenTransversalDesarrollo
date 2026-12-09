package cl.artemuro.controller;

import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.exception.PersistenciaException;
import cl.artemuro.model.exception.ValidacionNegocioException;
import cl.artemuro.repository.ArteMuroRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

/**
 * Controlador de la vista principal de ArteMuro.
 * Interactúa exclusivamente con ArteMuroRepository.
 */
public class MainController {

    private static final String CSS_PATH = "/css/styles.css";
    private static final String FORM_FXML_PATH = "/fxml/orden_form.fxml";

    @FXML
    private TextField txtBuscar;
    @FXML
    private Button btnRecargar;
    @FXML
    private Button btnNueva;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;

    @FXML
    private TableView<OrdenDecoracion> tblOrdenes;
    @FXML
    private TableColumn<OrdenDecoracion, String> colCodigo;
    @FXML
    private TableColumn<OrdenDecoracion, String> colTipo;
    @FXML
    private TableColumn<OrdenDecoracion, String> colCliente;
    @FXML
    private TableColumn<OrdenDecoracion, String> colEstado;
    @FXML
    private TableColumn<OrdenDecoracion, String> colValor;

    @FXML
    private Label lblResumen;
    @FXML
    private Label lblTotalSolicitudes;
    @FXML
    private Label lblSumaValores;

    private ArteMuroRepository repository;
    private FilteredList<OrdenDecoracion> ordenesFiltradas;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarSeleccionTabla();
        configurarBusquedaEnTiempoReal();
    }

    /**
     * Inyecta el repositorio central y realiza la carga inicial desde la base de datos.
     */
    public void setRepository(ArteMuroRepository repository) {
        this.repository = repository;
        this.ordenesFiltradas = new FilteredList<>(repository.getOrdenesObservable(), orden -> true);
        SortedList<OrdenDecoracion> ordenesOrdenadas = new SortedList<>(ordenesFiltradas);
        ordenesOrdenadas.comparatorProperty().bind(tblOrdenes.comparatorProperty());
        tblOrdenes.setItems(ordenesOrdenadas);

        cargarDesdeBaseDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoNombre()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getNombre() + " (" + cell.getValue().getCliente().getCodigo() + ")"));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getValorFormateado()));
    }

    private void configurarSeleccionTabla() {
        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                lblResumen.setText(actual.obtenerResumen());
            } else {
                lblResumen.setText("Seleccione una solicitud de la tabla para ver su resumen detallado.");
            }
        });
    }

    /**
     * Configura el filtro dinámico sin botón de confirmación.
     */
    private void configurarBusquedaEnTiempoReal() {
        txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) -> {
            if (ordenesFiltradas == null || repository == null) {
                return;
            }
            ordenesFiltradas.setPredicate(orden -> repository.coincideCriterio(orden, textoNuevo));
        });
    }

    private void cargarDesdeBaseDatos() {
        try {
            repository.cargarDatos();
            actualizarIndicadores();
        } catch (PersistenciaException e) {
            actualizarIndicadores();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    /**
     * Actualiza los indicadores de cantidad total y suma de valores.
     */
    private void actualizarIndicadores() {
        if (repository == null) {
            return;
        }
        lblTotalSolicitudes.setText(String.valueOf(repository.contarTotalSolicitudes()));
        lblSumaValores.setText(OrdenDecoracion.formatearMoneda(repository.calcularValorTotal()));
    }

    @FXML
    private void handleRecargar() {
        cargarDesdeBaseDatos();
    }

    @FXML
    private void handleNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarSolicitud() {
        OrdenDecoracion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Sin selección",
                    "Debe seleccionar una solicitud de la tabla para poder editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarSolicitud() {
        OrdenDecoracion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Sin selección",
                    "Debe seleccionar una solicitud de la tabla para poder eliminarla.");
            return;
        }

        Alert confirmacion = crearAlerta(Alert.AlertType.CONFIRMATION,
                "Confirmar eliminación",
                "¿Está seguro de eliminar la solicitud " + seleccionada.getCodigo()
                        + " del cliente " + seleccionada.getCliente().getNombre() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada);
                actualizarIndicadores();
                lblResumen.setText("Seleccione una solicitud de la tabla para ver su resumen detallado.");
            } catch (ValidacionNegocioException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenDecoracion ordenParaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FORM_FXML_PATH));
            Parent root = loader.load();

            OrdenFormController formController = loader.getController();
            formController.inicializarDatos(repository, ordenParaEditar);

            Stage dialogStage = new Stage();
            dialogStage.setTitle(ordenParaEditar == null
                    ? "ArteMuro - Registrar Solicitud"
                    : "ArteMuro - Editar Solicitud " + ordenParaEditar.getCodigo());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tblOrdenes.getScene().getWindow());
            dialogStage.setResizable(false);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            if (formController.isGuardadoExitoso()) {
                actualizarIndicadores();
                tblOrdenes.refresh();
                if (formController.getOrdenGuardada() != null) {
                    tblOrdenes.getSelectionModel().select(formController.getOrdenGuardada());
                }
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR,
                    "Error de interfaz",
                    "No se pudo abrir el formulario de solicitud: " + e.getMessage());
        }
    }

    private Alert crearAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (tblOrdenes.getScene() != null) {
            alert.initOwner(tblOrdenes.getScene().getWindow());
            alert.getDialogPane().getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());
        }
        return alert;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        crearAlerta(tipo, titulo, mensaje).showAndWait();
    }
}
