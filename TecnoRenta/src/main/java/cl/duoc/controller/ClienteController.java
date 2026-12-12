package cl.duoc.controller;

import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EstadoEquipo;
import cl.duoc.repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClienteController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String VISTA_EQUIPOS = "/view/main.fxml";
    private static final String VISTA_CLIENTES = "/view/clientes.fxml";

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

    @FXML
    private void onNavEquipos(ActionEvent event) {
        cambiarVista(event, VISTA_EQUIPOS);
    }

    @FXML
    private void onNavClientes(ActionEvent event) {
        cambiarVista(event, VISTA_CLIENTES);
    }

    @FXML
    private void onGuardarCliente() {
        try {
            Cliente cliente = construirDesdeFormulario();
            clienteRepository.guardar(cliente, enEdicion);
            cargarDatos();
            limpiarFormulario();
            mostrarExito("Cliente guardado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar al cliente " + seleccionado.getNombreCompleto() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            clienteRepository.eliminar(seleccionado.getIdCliente());
            if (enEdicion != null && enEdicion.getIdCliente() == seleccionado.getIdCliente()) {
                limpiarFormulario();
            }
            cargarDatos();
            mostrarExito("Cliente eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiarCliente() {
        limpiarFormulario();
        mostrarInfo("Formulario limpio.");
    }

    private Cliente construirDesdeFormulario() {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim().toUpperCase(LOCALE_CL);
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();

        if (rut.isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (!telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }

        return new Cliente(rut, nombre, telefono);
    }

    private void cambiarVista(ActionEvent event, String rutaFxml) {
        try {
            URL recurso = getClass().getResource(rutaFxml);
            if (recurso == null) {
                mostrarError("No se encontró la vista: " + rutaFxml);
                return;
            }
            Parent root = FXMLLoader.load(recurso);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            if (scene == null) {
                stage.setScene(new Scene(root));
            } else {
                scene.setRoot(root);
            }
        } catch (IOException e) {
            mostrarError("Error al cambiar de vista: " + e.getMessage());
        }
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

