package cl.duoc.controller;

import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EstadoEquipo;
import cl.duoc.repository.EquipoRepository;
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

public class MainController {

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

    private Equipo enEdicion;

    @FXML
    private void initialize() {
        tblEquipos.setPlaceholder(new Label("No hay equipos para mostrar."));
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Audiovisual", "Cómputo"));
        cmbFiltroTipo.setValue("Todos");
    }
}