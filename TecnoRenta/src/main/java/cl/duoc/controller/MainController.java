package cl.duoc.controller;

import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EquipoAudiovisual;
import cl.duoc.model.EquipoComputo;
import cl.duoc.model.EstadoEquipo;
import cl.duoc.repository.EquipoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TIPO_AUDIOVISUAL = "Audiovisual";
    private static final String TIPO_COMPUTO = "Cómputo";

    private final EquipoRepository equipoRepository = new EquipoRepository();

    @FXML private Button btnNavEquipos;
    @FXML private Button btnNavClientes;

    @FXML private Label lblCapacidad;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Equipo> tblEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colEspecificaciones;
    @FXML private TableColumn<Equipo, Integer> colDias;
    @FXML private TableColumn<Equipo, String> colValorBase;
    @FXML private TableColumn<Equipo, String> colGarantia;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colCostoTotal;

    @FXML private Label lblEstadoMensaje;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtDiasArriendo;
    @FXML private TextField txtValorBaseDiario;
    @FXML private ComboBox<EstadoEquipo> cmbEstado;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkGarantiaExtendida;

    @FXML private VBox boxAudiovisual;
    @FXML private ComboBox<String> cmbResolucion;
    @FXML private CheckBox chkIncluyeTripode;

    @FXML private VBox boxComputo;
    @FXML private TextField txtMemoriaRam;
    @FXML private CheckBox chkTarjetaDedicada;

    @FXML private Label lblCostoBase;
    @FXML private Label lblRecargos;
    @FXML private Label lblDescuentoCantidad;
    @FXML private Label lblCostoTotal;

    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    private final List<Equipo> todosLosEquipos = new ArrayList<>();
    private Equipo enEdicion;

    @FXML
    private void initialize() {
        tblEquipos.setPlaceholder(new Label("No hay equipos para mostrar."));
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", TIPO_AUDIOVISUAL, TIPO_COMPUTO));
        cmbFiltroTipo.setValue("Todos");

        cmbTipoEquipo.setItems(FXCollections.observableArrayList(TIPO_AUDIOVISUAL, TIPO_COMPUTO));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoEquipo.values()));
        cmbResolucion.setItems(FXCollections.observableArrayList(
                EquipoAudiovisual.RES_HD,
                EquipoAudiovisual.RES_FULL_HD,
                EquipoAudiovisual.RES_4K
        ));

        cmbTipoEquipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        configurarColumnas();
        cargarClientesEnCombo();
        cargarDatos();
        limpiarFormulario();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoEquipo()));
        colEspecificaciones.setCellValueFactory(c -> new SimpleStringProperty(formatearEspecificaciones(c.getValue())));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasArriendo()));
        colValorBase.setCellValueFactory(c -> new SimpleStringProperty(formatearMonto(c.getValue().getValorBaseDiario())));
        colGarantia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isGarantiaActiva() ? "Activa" : "No"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() != null ? c.getValue().getCliente().getNombreCompleto() : "Sin cliente"));
        colCostoTotal.setCellValueFactory(c -> {
            boolean descR4 = equipoRepository.aplicaDescuentoR4(todosLosEquipos, c.getValue().getCliente());
            return new SimpleStringProperty(formatearMonto(c.getValue().calcularCostoArriendoFinal(descR4)));
        });
    }

    private void cargarClientesEnCombo() {
        try {
            List<Cliente> clientes = equipoRepository.listarClientes();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (PersistenciaException e) {
            cmbCliente.setItems(FXCollections.observableArrayList());
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void cargarDatos() {
        try {
            todosLosEquipos.clear();
            todosLosEquipos.addAll(equipoRepository.listarEquipos());
            tblEquipos.setItems(FXCollections.observableArrayList(todosLosEquipos));
            actualizarCapacidad();
            mostrarExito("Listo • Cargado correctamente (" + todosLosEquipos.size() + " equipos).");
        } catch (PersistenciaException e) {
            todosLosEquipos.clear();
            tblEquipos.getItems().clear();
            actualizarCapacidad();
            mostrarError("Error al cargar equipos: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoEquipo.getValue();
        boolean esAudiovisual = TIPO_AUDIOVISUAL.equals(tipo);
        boolean esComputo = TIPO_COMPUTO.equals(tipo);

        boxAudiovisual.setVisible(esAudiovisual);
        boxAudiovisual.setManaged(esAudiovisual);

        boxComputo.setVisible(esComputo);
        boxComputo.setManaged(esComputo);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtCodigo.setDisable(false);
        txtCodigo.clear();

        cmbTipoEquipo.setDisable(false);
        cmbTipoEquipo.setValue(TIPO_AUDIOVISUAL);

        txtDiasArriendo.clear();
        txtValorBaseDiario.clear();
        cmbEstado.setValue(EstadoEquipo.DISPONIBLE);
        cmbCliente.setValue(null);
        chkGarantiaExtendida.setSelected(false);

        cmbResolucion.setValue(EquipoAudiovisual.RES_FULL_HD);
        chkIncluyeTripode.setSelected(false);

        txtMemoriaRam.clear();
        chkTarjetaDedicada.setSelected(false);

        actualizarCamposPorTipo();
        actualizarResumenCostos();
        tblEquipos.getSelectionModel().clearSelection();
    }

    private void actualizarResumenCostos() {
        lblCostoBase.setText("Costo Base: $0");
        lblRecargos.setText("Recargos: $0");
        lblDescuentoCantidad.setText("Descuento por Cantidad: $0");
        lblCostoTotal.setText("Costo Total Estimado: $0");
    }

    private void actualizarCapacidad() {
        long av = equipoRepository.contarPorTipo(todosLosEquipos, EquipoAudiovisual.class);
        long comp = equipoRepository.contarPorTipo(todosLosEquipos, EquipoComputo.class);
        lblCapacidad.setText("Audiovisuales: " + av + "/" + EquipoRepository.MAX_AUDIOVISUAL
                + " • Cómputo: " + comp + "/" + EquipoRepository.MAX_COMPUTO);
    }

    private String formatearEspecificaciones(Equipo equipo) {
        if (equipo instanceof EquipoAudiovisual av) {
            String tripode = av.isIncluyeTripode() ? "Con trípode" : "Sin trípode";
            return av.getResolucion() + " • " + tripode;
        }
        if (equipo instanceof EquipoComputo comp) {
            String gpu = comp.isTarjetaDedicada() ? "GPU dedicada" : "GPU integrada";
            return comp.getMemoriaRamGb() + " GB RAM • " + gpu;
        }
        return "";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #1e6b34;");
        lblEstadoMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #9e1b1b;");
        lblEstadoMensaje.setText(mensaje);
    }
}
