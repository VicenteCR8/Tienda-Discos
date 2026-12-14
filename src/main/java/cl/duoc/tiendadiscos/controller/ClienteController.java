package cl.duoc.tiendadiscos.controller;

import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.repository.ClienteRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Optional;

public class ClienteController {

    private ClienteRepository clienteRepository;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;

    @FXML private Label lblMensaje;

    private Cliente enEdicion;
    private Cliente ultimoRegistrado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tabla.setPlaceholder(new Label("No hay clientes registrados."));

        limpiarFormulario();
    }

    public void iniciar(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        cargarTabla();
    }

    public Cliente getUltimoRegistrado() {
        return ultimoRegistrado;
    }

    @FXML
    private void onRegistrar() {
        Cliente cliente;
        try {
            cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                clienteRepository.registrar(cliente);
                ultimoRegistrado = cliente;
                mostrarExito(cliente.getNombre() + " registrado correctamente.");
            } else {
                cliente.setId(enEdicion.getId());
                clienteRepository.actualizar(cliente);
                mostrarExito(cliente.getNombre() + " actualizado correctamente.");
            }
            cargarTabla();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtNombre.setText(seleccionado.getNombre());
        txtTelefono.setText(seleccionado.getTelefono());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando a " + seleccionado.getNombre() + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar cliente");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que quieres eliminar a " + seleccionado.getNombre() + "?");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            clienteRepository.eliminar(seleccionado);
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(seleccionado.getNombre() + " eliminado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(clienteRepository.listar()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer los clientes: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
