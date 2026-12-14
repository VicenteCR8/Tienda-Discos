package cl.duoc.tiendadiscos.controller;

import cl.duoc.tiendadiscos.App;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.CD;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Disco;
import cl.duoc.tiendadiscos.model.Vinilo;
import cl.duoc.tiendadiscos.repository.ClienteRepository;
import cl.duoc.tiendadiscos.repository.DiscoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class DiscoFormController {

    private DiscoRepository discoRepository;
    private ClienteRepository clienteRepository;
    private Disco original;
    private Disco discoGuardado;
    private File portadaNueva;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtCancion;
    @FXML private TextField txtArtista;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<Cliente> cbCliente;

    @FXML private TextField txtSello;
    @FXML private CheckBox chkEdicionLimitada;
    @FXML private CheckBox chkFirmado;

    @FXML private TextField txtCantidadDiscos;
    @FXML private ComboBox<String> cbEdicion;

    @FXML private ImageView imgPortada;
    @FXML private Label lblEstado;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Vinilo.TIPO, CD.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEdicion.setItems(FXCollections.observableArrayList(CD.ESTANDAR, CD.DELUXE, CD.REMASTERIZADA));
        actualizarCamposPorTipo();
    }

    public void iniciar(DiscoRepository discoRepository, ClienteRepository clienteRepository, Disco disco) {
        this.discoRepository = discoRepository;
        this.clienteRepository = clienteRepository;
        this.original = disco;
        cargarClientes();

        if (disco == null) {
            lblTitulo.setText("Registrar disco");
            lblEstado.setText("Se registra como " + Disco.RESERVADO + ".");
            btnGuardar.setText("Registrar");
            return;
        }

        lblTitulo.setText("Editar disco " + disco.getCodigo());
        cbTipo.setValue(disco.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(disco.getCodigo());
        txtCodigo.setDisable(true);
        txtCancion.setText(disco.getCancion());
        txtArtista.setText(disco.getArtista());
        txtAnio.setText(String.valueOf(disco.getAnioLanzamiento()));
        seleccionarCliente(disco.getCliente().getId());

        if (disco instanceof Vinilo) {
            Vinilo vinilo = (Vinilo) disco;
            txtSello.setText(vinilo.getSello());
            chkEdicionLimitada.setSelected(vinilo.isEdicionLimitada());
            chkFirmado.setSelected(vinilo.isFirmado());
        }
        if (disco instanceof CD) {
            CD cd = (CD) disco;
            txtCantidadDiscos.setText(String.valueOf(cd.getCantidadDiscos()));
            cbEdicion.setValue(cd.getEdicion());
        }

        lblEstado.setText("Estado: " + disco.getEstado() + ". El código y el formato no se pueden cambiar.");
        btnGuardar.setText("Guardar cambios");

        Path ruta = discoRepository.obtenerPortada(disco);
        if (Files.exists(ruta)) {
            imgPortada.setImage(cargarImagen(ruta));
        }
    }

    public Disco getDiscoGuardado() {
        return discoGuardado;
    }

    @FXML
    private void onGuardar() {
        Disco disco;
        try {
            disco = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (original == null) {
                discoRepository.registrar(disco, portadaNueva);
            } else {
                disco.setEstado(original.getEstado());
                discoRepository.actualizar(disco, original.getCliente(), portadaNueva);
            }
            discoGuardado = disco;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    @FXML
    private void onElegirPortada() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir portada del disco");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File archivo = selector.showOpenDialog(btnGuardar.getScene().getWindow());
        if (archivo != null) {
            portadaNueva = archivo;
            imgPortada.setImage(cargarImagen(archivo.toPath()));
            mostrarInfo("Portada elegida: " + archivo.getName() + ". Se guarda al presionar " + btnGuardar.getText() + ".");
        }
    }

    @FXML
    private void onNuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/clientes-view.fxml"));
            Stage ventana = new Stage();
            ventana.getIcons().add(new Image(App.class.getResource("view/icono.png").toString()));
            ventana.setTitle("Clientes");
            ventana.setScene(new Scene(loader.load()));
            ClienteController controller = loader.getController();
            controller.iniciar(clienteRepository);
            ventana.showAndWait();

            Cliente nuevo = controller.getUltimoRegistrado();
            cargarClientes();
            if (nuevo != null) {
                seleccionarCliente(nuevo.getId());
                mostrarInfo(nuevo.getNombre() + " quedó seleccionado como cliente del disco.");
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de clientes.");
        }
    }

    private Disco crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el formato del disco: Vinilo o CD.");
        }
        int anio = leerEntero(txtAnio.getText(), "El año debe ser un número, por ejemplo 1985.");

        if (tipo.equals(Vinilo.TIPO)) {
            return new Vinilo(txtCodigo.getText(), txtCancion.getText(), txtArtista.getText(), anio,
                    cbCliente.getValue(), obtenerNombreImagen(), txtSello.getText(),
                    chkEdicionLimitada.isSelected(), chkFirmado.isSelected());
        }

        int cantidadDiscos = leerEntero(txtCantidadDiscos.getText(),
                "La cantidad de discos debe ser un número entre " + CD.MINIMO_DISCOS + " y " + CD.MAXIMO_DISCOS + ".");
        return new CD(txtCodigo.getText(), txtCancion.getText(), txtArtista.getText(), anio,
                cbCliente.getValue(), obtenerNombreImagen(), cantidadDiscos, cbEdicion.getValue());
    }

    private String obtenerNombreImagen() {
        if (original != null) {
            return original.getImagen();
        }
        if (portadaNueva != null) {
            return portadaNueva.getName();
        }
        return null;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esVinilo = Vinilo.TIPO.equals(cbTipo.getValue());
        boolean esCD = CD.TIPO.equals(cbTipo.getValue());

        txtSello.setDisable(!esVinilo);
        chkEdicionLimitada.setDisable(!esVinilo);
        chkFirmado.setDisable(!esVinilo);
        txtCantidadDiscos.setDisable(!esCD);
        cbEdicion.setDisable(!esCD);

        if (esVinilo) {
            txtCodigo.setPromptText(Vinilo.PREFIJO + "-0001");
        } else if (esCD) {
            txtCodigo.setPromptText(CD.PREFIJO + "-0001");
        } else {
            txtCodigo.setPromptText("Elige primero el formato");
        }
    }

    private void cargarClientes() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteRepository.listar()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarCliente(int id) {
        for (Cliente cliente : cbCliente.getItems()) {
            if (cliente.getId() == id) {
                cbCliente.setValue(cliente);
                return;
            }
        }
    }

    private Image cargarImagen(Path ruta) {
        try (InputStream entrada = Files.newInputStream(ruta)) {
            return new Image(entrada);
        } catch (IOException e) {
            return null;
        }
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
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
