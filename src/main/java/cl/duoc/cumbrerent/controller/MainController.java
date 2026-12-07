package cl.duoc.cumbrerent.controller;

import cl.duoc.cumbrerent.model.EquipoOutdoor;
import cl.duoc.cumbrerent.repository.ClienteRepository;
import cl.duoc.cumbrerent.repository.EquipoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<EquipoOutdoor> tablaEquipos;
    @FXML private TableColumn<EquipoOutdoor, String> colCodigo;
    @FXML private TableColumn<EquipoOutdoor, String> colTipo;
    @FXML private TableColumn<EquipoOutdoor, String> colEquipo;
    @FXML private TableColumn<EquipoOutdoor, String> colCliente;
    @FXML private TableColumn<EquipoOutdoor, String> colEstado;
    @FXML private TableColumn<EquipoOutdoor, String> colValor;

    @FXML private Label lblResumen;

    private EquipoRepository equipoRepository;
    private ClienteRepository clienteRepository;

    private final ObservableList<EquipoOutdoor> listaEquipos = FXCollections.observableArrayList();
    private FilteredList<EquipoOutdoor> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        formatoMoneda.setMaximumFractionDigits(0);
        configurarColumnas();
        configurarBusquedaEnTiempoReal();

        // Deshabilitar Editar y Eliminar cuando no hay ninguna fila seleccionada
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        tablaEquipos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            boolean sinSeleccion = (seleccionado == null);
            btnEditar.setDisable(sinSeleccion);
            btnEliminar.setDisable(sinSeleccion);
        });
    }

    public void configurarRepositorios(EquipoRepository equipoRepo, ClienteRepository clienteRepo) {
        this.equipoRepository = equipoRepo;
        this.clienteRepository = clienteRepo;
        cargarEquipos();
    }

    @FXML
    private void onNuevoEquipo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarEquipo() {
        EquipoOutdoor seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Selecciona un equipo de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarEquipo() {
        EquipoOutdoor seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Selecciona un equipo de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el equipo " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(
                seleccionado.getTipo() + " " + seleccionado.getMarca() + " " + seleccionado.getModelo()
                        + "\nCliente: " + seleccionado.getCliente().getNombreCompleto()
                        + "\n\nEsta acción no se puede deshacer."
        );

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = equipoRepository.eliminar(seleccionado.getCodigo());
                if (eliminado) {
                    cargarEquipos(); // Recarga y recalcula automáticamente el descuento R4
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING, "No eliminado",
                            "El equipo ya no existe en la base de datos.");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                        "No se pudo eliminar el equipo en MySQL: " + e.getMessage());
            }
        }
    }

    // --- Métodos auxiliares privados ---

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCodigo()));

        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getTipo()));

        colEquipo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getMarca() + " " + dato.getValue().getModelo()));

        colCliente.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCliente().toString()));

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getEstado()));

        colValor.setCellValueFactory(dato -> {
            EquipoOutdoor equipo = dato.getValue();
            int costoBase = equipo.calcularCostoBase();
            int costoFinal = equipoRepository.calcularCostoFinal(equipo, listaEquipos);
            String texto = formatoMoneda.format(costoFinal);
            if (costoFinal < costoBase) {
                texto += " (-10%)";
            }
            return new SimpleStringProperty(texto);
        });
    }

    private void configurarBusquedaEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaEquipos, e -> true);
        tablaEquipos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) -> {
            String filtro = (textoNuevo == null) ? "" : textoNuevo.trim().toLowerCase();

            listaFiltrada.setPredicate(equipo -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = equipo.getCodigo().toLowerCase().contains(filtro);
                boolean coincideRut = equipo.getCliente().getRut().toLowerCase().contains(filtro);
                boolean coincideNombre = equipo.getCliente().getNombreCompleto().toLowerCase().contains(filtro);
                return coincideCodigo || coincideRut || coincideNombre;
            });

            actualizarResumen();
        });
    }

    private void cargarEquipos() {
        try {
            List<EquipoOutdoor> equipos = equipoRepository.listarTodos();
            listaEquipos.setAll(equipos);
            tablaEquipos.refresh(); // Asegura recalcular la columna de valor (R4)
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudieron cargar los equipos desde MySQL: " + e.getMessage());
        }
    }

    private void abrirFormulario(EquipoOutdoor equipoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/cumbrerent/view/equipo-form-view.fxml")
            );
            Parent root = loader.load();

            EquipoFormController formController = loader.getController();
            formController.configurarRepositorios(equipoRepository, clienteRepository);

            if (equipoAEditar != null) {
                formController.cargarEquipoParaEdicion(equipoAEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(equipoAEditar == null ? "CumbreRent — Nuevo Equipo" : "CumbreRent — Editar Equipo");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaEquipos.getScene().getWindow());
            modal.setScene(new Scene(root));
            modal.showAndWait();

            if (formController.isGuardado()) {
                cargarEquipos();
            }

        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario",
                    "No se pudo cargar la vista del formulario: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int mostrados = (listaFiltrada != null) ? listaFiltrada.size() : 0;
        int total = listaEquipos.size();
        if (mostrados == total) {
            lblResumen.setText("Equipos registrados: " + total);
        } else {
            lblResumen.setText("Mostrando " + mostrados + " de " + total + " equipos");
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("CumbreRent");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}