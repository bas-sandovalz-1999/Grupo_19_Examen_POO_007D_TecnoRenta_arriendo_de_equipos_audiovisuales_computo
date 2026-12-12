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
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    private static final String VISTA_EQUIPOS = "/view/main.fxml";
    private static final String VISTA_CLIENTES = "/view/cliente.fxml";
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

        cmbTipoEquipo.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarCamposPorTipo();
            actualizarResumenCostos();
        });

        cmbEstado.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarDisponibilidadCliente();
            actualizarResumenCostos();
        });

        chkIncluyeTripode.selectedProperty().addListener((obs, ant, act) -> actualizarResumenCostos());
        chkTarjetaDedicada.selectedProperty().addListener((obs, ant, act) -> actualizarResumenCostos());
        cmbCliente.valueProperty().addListener((obs, ant, act) -> actualizarResumenCostos());
        txtDiasArriendo.textProperty().addListener((obs, ant, act) -> actualizarResumenCostos());
        txtValorBaseDiario.textProperty().addListener((obs, ant, act) -> actualizarResumenCostos());
        txtMemoriaRam.textProperty().addListener((obs, ant, act) -> actualizarResumenCostos());

        cmbFiltroTipo.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());

        tblEquipos.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });

        configurarColumnas();
        cargarClientesEnCombo();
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

    @FXML
    private void onGuardar() {
        try {
            Equipo equipo = construirDesdeFormulario();
            equipoRepository.guardar(equipo, enEdicion);
            cargarClientesEnCombo();
            cargarDatos();
            limpiarFormulario();
            mostrarExito("Equipo guardado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el equipo " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            equipoRepository.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarClientesEnCombo();
            cargarDatos();
            mostrarExito("Equipo eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        mostrarInfo("Formulario limpio.");
    }

    @FXML
    private void onAbrirClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/clientes.fxml"));
            Parent root = loader.load();

            Stage modal = new Stage();
            modal.setTitle("TecnoRenta • Gestión de Clientes");
            modal.initModality(Modality.APPLICATION_MODAL);
            if (btnNavClientes != null && btnNavClientes.getScene() != null) {
                modal.initOwner(btnNavClientes.getScene().getWindow());
            }
            modal.setScene(new Scene(root));
            modal.setResizable(false);
            modal.showAndWait();

            cargarClientesEnCombo();
            cargarDatos();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de clientes: " + e.getMessage());
        }
    }

    private Equipo construirDesdeFormulario() {
        String tipo = cmbTipoEquipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona un tipo de equipo.");
        }
        int dias = parsearEntero(txtDiasArriendo.getText(), "Los días de arriendo deben ser un número entero.");
        double valorBase = parsearDouble(txtValorBaseDiario.getText(), "El valor base diario debe ser un número válido.");
        EstadoEquipo estado = cmbEstado.getValue();
        Cliente cliente = (estado == EstadoEquipo.ARRENDADO) ? cmbCliente.getValue() : null;
        boolean garantia = chkGarantiaExtendida.isSelected();

        Equipo equipo;
        if (TIPO_AUDIOVISUAL.equals(tipo)) {
            equipo = new EquipoAudiovisual(
                    txtCodigo.getText(), dias, valorBase, cmbResolucion.getValue(), chkIncluyeTripode.isSelected()
            );
        } else {
            int ram = parsearEntero(txtMemoriaRam.getText(), "La memoria RAM debe ser un número entero.");
            equipo = new EquipoComputo(
                    txtCodigo.getText(), dias, valorBase, ram, chkTarjetaDedicada.isSelected()
            );
        }

        equipo.setEstado(estado);
        equipo.setGarantiaActiva(garantia);
        equipo.setCliente(cliente);
        return equipo;
    }

    private void cargarEnFormulario(Equipo equipo) {
        enEdicion = equipo;
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true);
        txtDiasArriendo.setText(String.valueOf(equipo.getDiasArriendo()));
        txtValorBaseDiario.setText(String.valueOf(equipo.getValorBaseDiario()));
        cmbEstado.setValue(equipo.getEstado());
        chkGarantiaExtendida.setSelected(equipo.isGarantiaActiva());

        actualizarDisponibilidadCliente();

        if (equipo.getCliente() != null) {
            for (Cliente c : cmbCliente.getItems()) {
                if (c.getIdCliente() == equipo.getCliente().getIdCliente()) {
                    cmbCliente.setValue(c);
                    break;
                }
            }
        } else {
            cmbCliente.setValue(null);
        }

        if (equipo instanceof EquipoAudiovisual av) {
            cmbTipoEquipo.setDisable(true);
            cmbTipoEquipo.setValue(TIPO_AUDIOVISUAL);
            cmbResolucion.setValue(av.getResolucion());
            chkIncluyeTripode.setSelected(av.isIncluyeTripode());
        } else if (equipo instanceof EquipoComputo comp) {
            cmbTipoEquipo.setDisable(true);
            cmbTipoEquipo.setValue(TIPO_COMPUTO);
            txtMemoriaRam.setText(String.valueOf(comp.getMemoriaRamGb()));
            chkTarjetaDedicada.setSelected(comp.isTarjetaDedicada());
        }

        actualizarCamposPorTipo();
        actualizarResumenCostos();
    }

    private void aplicarFiltros() {
        String filtroTipo = cmbFiltroTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase(LOCALE_CL);

        List<Equipo> filtrados = todosLosEquipos.stream()
                .filter(e -> {
                    if (TIPO_AUDIOVISUAL.equals(filtroTipo)) {
                        return e instanceof EquipoAudiovisual;
                    }
                    if (TIPO_COMPUTO.equals(filtroTipo)) {
                        return e instanceof EquipoComputo;
                    }
                    return true;
                })
                .filter(e -> {
                    if (texto.isEmpty()) {
                        return true;
                    }
                    boolean coincideCodigo = e.getCodigo() != null && e.getCodigo().toLowerCase(LOCALE_CL).contains(texto);
                    boolean coincideCliente = e.getCliente() != null
                            && e.getCliente().getNombreCompleto().toLowerCase(LOCALE_CL).contains(texto);
                    return coincideCodigo || coincideCliente;
                })
                .toList();

        tblEquipos.setItems(FXCollections.observableArrayList(filtrados));
    }

    private void actualizarResumenCostos() {
        try {
            int dias = Integer.parseInt(txtDiasArriendo.getText().trim());
            double valorBase = Double.parseDouble(txtValorBaseDiario.getText().trim());
            if (dias < Equipo.DURACION_MINIMA || dias > Equipo.DURACION_MAXIMA || valorBase <= 0) {
                resetearLabelsCostos();
                return;
            }

            double base = dias * valorBase;
            double conRecargo = base;
            String tipo = cmbTipoEquipo.getValue();

            if (TIPO_AUDIOVISUAL.equals(tipo) && chkIncluyeTripode.isSelected()) {
                conRecargo += base * EquipoAudiovisual.RECARGO_TRIPODE;
            } else if (TIPO_COMPUTO.equals(tipo)) {
                try {
                    int ram = Integer.parseInt(txtMemoriaRam.getText().trim());
                    if (ram >= EquipoComputo.UMBRAL_RECARGO_RAM) {
                        conRecargo += base * EquipoComputo.RECARGO_RAM;
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            double recargos = conRecargo - base;
            boolean aplicaR4 = equipoRepository.aplicaDescuentoR4Proyectado(
                    todosLosEquipos,
                    cmbCliente.getValue(),
                    cmbEstado.getValue(),
                    enEdicion
            );
            double descuento = aplicaR4 ? conRecargo * Equipo.DESCUENTO_CANTIDAD : 0.0;
            double total = conRecargo - descuento;

            lblCostoBase.setText("Costo Base: " + formatearMonto(base));
            lblRecargos.setText("Recargos: " + formatearMonto(recargos));
            lblDescuentoCantidad.setText("Descuento por Cantidad: -" + formatearMonto(descuento));
            lblCostoTotal.setText("Costo Total Estimado: " + formatearMonto(total));
        } catch (NumberFormatException | NullPointerException e) {
            resetearLabelsCostos();
        }
    }

    private void resetearLabelsCostos() {
        lblCostoBase.setText("Costo Base: $0");
        lblRecargos.setText("Recargos: $0");
        lblDescuentoCantidad.setText("Descuento por Cantidad: $0");
        lblCostoTotal.setText("Costo Total Estimado: $0");
    }

    private int parsearEntero(String valor, String mensajeError) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double parsearDouble(String valor, String mensajeError) {
        try {
            return Double.parseDouble(valor.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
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
            aplicarFiltros();
            actualizarCapacidad();
            mostrarExito("Listo • Cargado correctamente (" + todosLosEquipos.size() + " equipos).");
        } catch (PersistenciaException e) {
            todosLosEquipos.clear();
            tblEquipos.getItems().clear();
            actualizarCapacidad();
            mostrarError("Error al cargar equipos: " + e.getMessage());
        }
    }

    private void actualizarDisponibilidadCliente() {
        boolean esArrendado = cmbEstado.getValue() == EstadoEquipo.ARRENDADO;
        cmbCliente.setDisable(!esArrendado);
        if (!esArrendado) {
            cmbCliente.setValue(null);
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

        actualizarDisponibilidadCliente();
        chkGarantiaExtendida.setSelected(false);

        cmbResolucion.setValue(EquipoAudiovisual.RES_FULL_HD);
        chkIncluyeTripode.setSelected(false);

        txtMemoriaRam.clear();
        chkTarjetaDedicada.setSelected(false);

        actualizarCamposPorTipo();
        resetearLabelsCostos();
        tblEquipos.getSelectionModel().clearSelection();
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

    private void mostrarInfo(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #1f3a56;");
        lblEstadoMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblEstadoMensaje.setStyle("-fx-text-fill: #9e1b1b;");
        lblEstadoMensaje.setText(mensaje);
    }
}

