package cl.duoc.cumbrerent.controller;

import cl.duoc.cumbrerent.model.Carpa;
import cl.duoc.cumbrerent.model.Cliente;
import cl.duoc.cumbrerent.model.EquipoOutdoor;
import cl.duoc.cumbrerent.model.SacoDeDormir;
import cl.duoc.cumbrerent.repository.ClienteRepository;
import cl.duoc.cumbrerent.repository.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class EquipoFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPeso;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxCarpa;
    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<String> cmbTemporada;

    @FXML private VBox boxSaco;
    @FXML private TextField txtTempMinima;
    @FXML private ComboBox<String> cmbRelleno;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private GridPane gridNuevoCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    private EquipoRepository equipoRepository;
    private ClienteRepository clienteRepository;
    private EquipoOutdoor equipoEnEdicion;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Carpa", "Saco de dormir"));
        cmbEstado.setItems(FXCollections.observableArrayList(EquipoOutdoor.ESTADOS_VALIDOS));
        cmbTemporada.setItems(FXCollections.observableArrayList(Carpa.TEMPORADAS_VALIDAS));
        cmbRelleno.setItems(FXCollections.observableArrayList(SacoDeDormir.RELLENOS_VALIDOS));

        // Al elegir tipo, solo quedan habilitados los campos de ese tipo (RF6)
        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));

        // Al marcar "Registrar nuevo cliente", se habilitan los campos de cliente nuevo (RF1)
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, crearNuevo) -> actualizarModoCliente(crearNuevo));

        // Estado inicial del formulario
        cmbTipo.setValue("Carpa");
        cmbEstado.setValue("Reservado");
        cmbEstado.setDisable(true); // Todo equipo nuevo parte en "Reservado" (C6)
        actualizarCamposPorTipo("Carpa");
        actualizarModoCliente(false);
    }

    public void configurarRepositorios(EquipoRepository equipoRepo, ClienteRepository clienteRepo) {
        this.equipoRepository = equipoRepo;
        this.clienteRepository = clienteRepo;
        cargarClientes();
    }

    public void cargarEquipoParaEdicion(EquipoOutdoor equipo) {
        this.equipoEnEdicion = equipo;
        lblTituloFormulario.setText("Editar Equipo: " + equipo.getCodigo());

        cmbTipo.setValue(equipo.getTipo());
        cmbTipo.setDisable(true);

        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true); // Identificador no editable (C5 / RF4)

        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtPeso.setText(String.valueOf(equipo.getPesoKg()));
        txtDias.setText(String.valueOf(equipo.getDiasArriendo()));

        cmbEstado.setValue(equipo.getEstado());
        cmbEstado.setDisable(false);

        if (equipo instanceof Carpa carpa) {
            txtCapacidad.setText(String.valueOf(carpa.getCapacidadPersonas()));
            cmbTemporada.setValue(carpa.getTemporada());
        } else if (equipo instanceof SacoDeDormir saco) {
            txtTempMinima.setText(String.valueOf(saco.getTempMinimaC()));
            cmbRelleno.setValue(saco.getTipoRelleno());
        }

        cmbCliente.setValue(equipo.getCliente());
        actualizarCamposPorTipo(equipo.getTipo());
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        try {
            // 1. Validar y construir objetos en memoria (sin tocar la BD todavía)
            Cliente clienteSeleccionado = obtenerCliente();
            EquipoOutdoor equipo = construirEquipo(clienteSeleccionado);

            // 2. Verificar duplicados antes de insertar nada en MySQL
            if (chkNuevoCliente.isSelected()
                    && clienteRepository.buscarPorRut(clienteSeleccionado.getRut()) != null) {
                throw new IllegalArgumentException(
                        "Ya existe un cliente registrado con el RUT " + clienteSeleccionado.getRut() + "."
                );
            }

            if (equipoEnEdicion == null
                    && equipoRepository.buscarPorCodigo(equipo.getCodigo()) != null) {
                throw new IllegalArgumentException(
                        "Ya existe un equipo registrado con el código " + equipo.getCodigo() + "."
                );
            }

            // 3. Con todo validado, recién ahora guardamos en MySQL
            if (chkNuevoCliente.isSelected()) {
                clienteRepository.registrar(clienteSeleccionado);
            }

            if (equipoEnEdicion == null) {
                equipoRepository.registrar(equipo);
            } else {
                equipoRepository.actualizar(equipo);
            }

            guardado = true;
            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarError("Formato numérico inválido",
                    "Verifica que peso, días, capacidad o temperatura contengan números válidos.");
        } catch (IllegalArgumentException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos",
                    "No se pudo guardar la información en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardado = false;
        cerrarVentana();
    }

    // --- Métodos auxiliares privados ---

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteRepository.listarTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes",
                    "No se pudieron obtener los clientes desde la base de datos: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esCarpa = "Carpa".equals(tipo);
        boolean esSaco = "Saco de dormir".equals(tipo);

        boxCarpa.setDisable(!esCarpa);
        boxSaco.setDisable(!esSaco);
    }

    private void actualizarModoCliente(boolean crearNuevo) {
        cmbCliente.setDisable(crearNuevo);
        gridNuevoCliente.setDisable(!crearNuevo);
    }

    private Cliente obtenerCliente() {
        if (chkNuevoCliente.isSelected()) {
            return new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );
        }

        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un cliente registrado o marcar la opción para crear uno nuevo."
            );
        }
        return seleccionado;
    }

    private EquipoOutdoor construirEquipo(Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null || tipo.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar un tipo de equipo.");
        }

        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        double pesoKg = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
        int diasArriendo = Integer.parseInt(txtDias.getText().trim());
        String estado = cmbEstado.getValue();

        if ("Carpa".equals(tipo)) {
            int capacidad = Integer.parseInt(txtCapacidad.getText().trim());
            String temporada = cmbTemporada.getValue();
            if (equipoEnEdicion == null) {
                return new Carpa(codigo, marca, modelo, pesoKg, diasArriendo, cliente, capacidad, temporada);
            }
            return new Carpa(codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente, capacidad, temporada);
        } else {
            int tempMinima = Integer.parseInt(txtTempMinima.getText().trim());
            String relleno = cmbRelleno.getValue();
            if (equipoEnEdicion == null) {
                return new SacoDeDormir(codigo, marca, modelo, pesoKg, diasArriendo, cliente, tempMinima, relleno);
            }
            return new SacoDeDormir(codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente, tempMinima, relleno);
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Validación");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
