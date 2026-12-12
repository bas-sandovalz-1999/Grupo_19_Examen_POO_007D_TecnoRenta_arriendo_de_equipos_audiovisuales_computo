package cl.duoc.controller;

import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EstadoEquipo;
import cl.duoc.repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClienteController {
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ClienteRepository clienteRepository = new ClienteRepository();

    @FXML private Button btnNavEquipos;
    @FXML private Button btnNavClientes;

    @FXML private Label lblLimiteCliente;
    @FXML private TextField txtBuscarCliente;

    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombreCompleto;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colEquiposArrendados;
    @FXML private TableColumn<Cliente, String> colDescuentoR4;
    @FXML private TableColumn<Cliente, String> colEstadoArriendos;

    @FXML private Label lblEstadoMensaje;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private ListView<String> lstEquiposCliente;
    @FXML private Label lblResumenEquiposCliente;
    @FXML private Label lblEstadoDescuentoR4;

    @FXML private Button btnGuardarCliente;
    @FXML private Button btnEliminarCliente;
    @FXML private Button btnLimpiarCliente;

    private final List<Cliente> todosLosClientes = new ArrayList<>();
    private final List<Equipo> todosLosEquipos = new ArrayList<>();
    private Cliente enEdicion;

    @FXML
    private void initialize() {
        tblClientes.setPlaceholder(new Label("No hay clientes para mostrar."));
        lstEquiposCliente.setPlaceholder(new Label("Sin equipos asociados."));

        txtBuscarCliente.textProperty().addListener((obs, ant, act) -> aplicarFiltro());

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });

        configurarColumnas();
        cargarDatos();
        limpiarFormulario();
    }

    private void configurarColumnas() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreCompleto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        colEquiposArrendados.setCellValueFactory(c -> {
            List<Equipo> asociados = clienteRepository.equiposDeCliente(todosLosEquipos, c.getValue().getIdCliente());
            if (asociados.isEmpty()) {
                return new SimpleStringProperty("Ninguno");
            }
            String resumen = asociados.stream()
                    .map(Equipo::getCodigo)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("Ninguno");
            return new SimpleStringProperty(resumen);
        });

        colDescuentoR4.setCellValueFactory(c -> {
            boolean aplica = clienteRepository.aplicaDescuento(todosLosEquipos, c.getValue().getIdCliente());
            return new SimpleStringProperty(aplica ? "10% activo" : "No aplica");
        });

        colEstadoArriendos.setCellValueFactory(c -> {
            long arrendados = clienteRepository.contarArrendadosDeCliente(todosLosEquipos, c.getValue().getIdCliente());
            return new SimpleStringProperty(arrendados + " / " + ClienteRepository.MAX_EQUIPOS_POR_CLIENTE + " arrendados");
        });
    }

    private void cargarDatos() {
        try {
            todosLosEquipos.clear();
            todosLosEquipos.addAll(clienteRepository.listarEquipos());

            todosLosClientes.clear();
            todosLosClientes.addAll(clienteRepository.listarClientes());

            aplicarFiltro();
            mostrarExito("Listo • Cargado correctamente (" + todosLosClientes.size() + " clientes).");
        } catch (PersistenciaException e) {
            todosLosClientes.clear();
            todosLosEquipos.clear();
            tblClientes.getItems().clear();
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscarCliente.getText() == null ? "" : txtBuscarCliente.getText().trim().toLowerCase(LOCALE_CL);
        if (texto.isEmpty()) {
            tblClientes.setItems(FXCollections.observableArrayList(todosLosClientes));
            return;
        }
        List<Cliente> filtrados = todosLosClientes.stream()
                .filter(c -> {
                    boolean coincideRut = c.getRut() != null && c.getRut().toLowerCase(LOCALE_CL).contains(texto);
                    boolean coincideNombre = c.getNombreCompleto() != null
                            && c.getNombreCompleto().toLowerCase(LOCALE_CL).contains(texto);
                    return coincideRut || coincideNombre;
                })
                .toList();
        tblClientes.setItems(FXCollections.observableArrayList(filtrados));
    }

    private void cargarEnFormulario(Cliente cliente) {
        enEdicion = cliente;
        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombreCompleto());
        txtTelefono.setText(cliente.getTelefono());
        actualizarDetalleEquipos(cliente);
    }

    private void actualizarDetalleEquipos(Cliente cliente) {
        if (cliente == null) {
            lstEquiposCliente.setItems(FXCollections.observableArrayList());
            lblResumenEquiposCliente.setText("Total: 0 / " + ClienteRepository.MAX_EQUIPOS_POR_CLIENTE + " equipos asociados");
            lblEstadoDescuentoR4.setText("Descuento del 10% desde 3 equipos: No aplica");
            return;
        }

        List<Equipo> asociados = clienteRepository.equiposDeCliente(todosLosEquipos, cliente.getIdCliente());
        List<String> items = asociados.stream()
                .map(e -> {
                    String estado = e.getEstado() == EstadoEquipo.ARRENDADO ? "Arrendado" : e.getEstado().getDescripcion();
                    return e.getCodigo() + " (" + e.getTipoEquipo() + " • " + estado + ")";
                })
                .toList();

        lstEquiposCliente.setItems(FXCollections.observableArrayList(items));
        lblResumenEquiposCliente.setText("Total: " + asociados.size() + " / " + ClienteRepository.MAX_EQUIPOS_POR_CLIENTE + " equipos asociados");

        boolean aplicaDescuento = clienteRepository.aplicaDescuento(todosLosEquipos, cliente.getIdCliente());
        lblEstadoDescuentoR4.setText("Descuento del 10% desde 3 equipos: " + (aplicaDescuento ? "Activo" : "No aplica"));
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        tblClientes.getSelectionModel().clearSelection();
        actualizarDetalleEquipos(null);
    }

    private void mostrarExito(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #1e6b34;");
        lblEstadoMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #1f3a56;");
        lblEstadoMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #9e1b1b;");
        lblEstadoMensaje.setText(mensaje);
    }


}
