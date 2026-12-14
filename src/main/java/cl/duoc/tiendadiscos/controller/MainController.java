package cl.duoc.tiendadiscos.controller;

import cl.duoc.tiendadiscos.App;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.CD;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Coleccionable;
import cl.duoc.tiendadiscos.model.Disco;
import cl.duoc.tiendadiscos.model.Vinilo;
import cl.duoc.tiendadiscos.repository.ClienteRepository;
import cl.duoc.tiendadiscos.repository.DiscoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";

    private DiscoRepository discoRepository;
    private ClienteRepository clienteRepository;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltro;

    @FXML private Label lblTotal;
    @FXML private Label lblReservados;
    @FXML private Label lblPagados;
    @FXML private Label lblEntregados;
    @FXML private Label lblValorTotal;

    @FXML private TableView<Disco> tabla;
    @FXML private TableColumn<Disco, String> colCodigo;
    @FXML private TableColumn<Disco, String> colTipo;
    @FXML private TableColumn<Disco, String> colCancion;
    @FXML private TableColumn<Disco, String> colArtista;
    @FXML private TableColumn<Disco, Integer> colAnio;
    @FXML private TableColumn<Disco, String> colCliente;
    @FXML private TableColumn<Disco, String> colEstado;
    @FXML private TableColumn<Disco, String> colPrecio;

    @FXML private ImageView imgPortada;
    @FXML private Label lblDetalle;
    @FXML private Label lblEstado;
    @FXML private Button btnAvanzar;

    @FXML private Label lblMensaje;

    private final ObservableList<Disco> discos = FXCollections.observableArrayList();
    private final FilteredList<Disco> discosFiltrados = new FilteredList<>(discos, d -> true);

    @FXML
    private void initialize() {
        cbFiltro.setItems(FXCollections.observableArrayList(TODOS, Vinilo.TIPO, CD.TIPO));
        cbFiltro.setValue(TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltro.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCancion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCancion()));
        colArtista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArtista()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioLanzamiento()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));
        tabla.setItems(discosFiltrados);
        tabla.setPlaceholder(new Label("No hay discos para mostrar."));
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Disco disco, boolean vacia) {
                super.updateItem(disco, vacia);
                getStyleClass().removeAll("fila-reservado", "fila-pagado", "fila-entregado");
                if (!vacia && disco != null) {
                    getStyleClass().add("fila-" + disco.getEstado().toLowerCase());
                }
            }
        });
        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarDetalle(actual));

        mostrarDetalle(null);
    }

    public void iniciar(DiscoRepository discoRepository, ClienteRepository clienteRepository) {
        this.discoRepository = discoRepository;
        this.clienteRepository = clienteRepository;
        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Disco seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un disco de la tabla para editar.");
            return;
        }
        if (!seleccionado.sePuedeModificar()) {
            mostrarError("El disco " + seleccionado.getCodigo() + " ya fue entregado y no se puede editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Disco seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un disco de la tabla para eliminar.");
            return;
        }
        if (!seleccionado.sePuedeModificar()) {
            mostrarError("El disco " + seleccionado.getCodigo() + " ya fue entregado y no se puede eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar disco");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que quieres eliminar " + describir(seleccionado) + "?");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            discoRepository.eliminar(seleccionado);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Disco seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un disco de la tabla para avanzar su estado.");
            return;
        }
        String siguiente = seleccionado.getSiguienteEstado();
        if (siguiente == null) {
            mostrarError("El disco " + seleccionado.getCodigo() + " ya fue entregado, no puede avanzar más.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Avanzar estado");
        alerta.setHeaderText("¿Pasar " + describir(seleccionado) + " de " + seleccionado.getEstado()
                + " a " + siguiente + "?");
        alerta.setContentText("El estado no se puede retroceder.");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("El estado no cambió.");
            return;
        }

        String codigo = seleccionado.getCodigo();
        try {
            discoRepository.avanzarEstado(seleccionado);
            cargarTabla();
            seleccionar(codigo);
            mostrarExito("El disco " + codigo + " ahora está " + siguiente + ".");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/clientes-view.fxml"));
            Stage ventana = new Stage();
            ventana.getIcons().add(new Image(App.class.getResource("view/icono.png").toString()));
            ventana.setTitle("Clientes");
            ventana.setScene(new Scene(loader.load()));
            ClienteController controller = loader.getController();
            controller.iniciar(clienteRepository);
            ventana.showAndWait();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de clientes.");
        }
    }

    private void abrirFormulario(Disco disco) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/disco-form-view.fxml"));
            Stage ventana = new Stage();
            ventana.getIcons().add(new Image(App.class.getResource("view/icono.png").toString()));
            ventana.setScene(new Scene(loader.load()));
            DiscoFormController formulario = loader.getController();
            formulario.iniciar(discoRepository, clienteRepository, disco);
            if (disco == null) {
                ventana.setTitle("Registrar disco");
            } else {
                ventana.setTitle("Editar disco " + disco.getCodigo());
            }
            ventana.showAndWait();

            Disco guardado = formulario.getDiscoGuardado();
            cargarTabla();
            if (guardado == null) {
                return;
            }
            seleccionar(guardado.getCodigo());
            if (disco == null) {
                mostrarExito(describir(guardado) + " registrado como " + guardado.getEstado()
                        + " para " + guardado.getCliente().getNombre() + ".");
            } else {
                mostrarExito(describir(guardado) + " actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario del disco.");
        }
    }

    private void cargarTabla() {
        try {
            discos.setAll(discoRepository.listar());
        } catch (PersistenciaException e) {
            discos.clear();
            mostrarError(e.getMessage());
        }
        actualizarIndicadores();
    }

    private void seleccionar(String codigo) {
        for (Disco disco : tabla.getItems()) {
            if (disco.getCodigo().equals(codigo)) {
                tabla.getSelectionModel().select(disco);
                tabla.scrollTo(disco);
                return;
            }
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltro.getValue();
        discosFiltrados.setPredicate(d -> {
            Cliente cliente = d.getCliente();
            boolean coincideTexto = d.getCodigo().toLowerCase().contains(texto)
                    || cliente.getNombre().toLowerCase().contains(texto)
                    || cliente.getRut().toLowerCase().contains(texto)
                    || d.getCancion().toLowerCase().contains(texto)
                    || d.getArtista().toLowerCase().contains(texto);
            boolean coincideTipo = TODOS.equals(tipo) || d.getTipo().equals(tipo);
            return coincideTexto && coincideTipo;
        });
    }

    private void actualizarIndicadores() {
        int reservados = 0;
        int pagados = 0;
        int entregados = 0;
        double valorTotal = 0;
        for (Disco disco : discos) {
            valorTotal += disco.calcularPrecio();
            switch (disco.getEstado()) {
                case Disco.RESERVADO -> reservados++;
                case Disco.PAGADO -> pagados++;
                case Disco.ENTREGADO -> entregados++;
            }
        }
        lblTotal.setText("Discos: " + discos.size());
        lblReservados.setText("Reservados: " + reservados);
        lblPagados.setText("Pagados: " + pagados);
        lblEntregados.setText("Entregados: " + entregados);
        lblValorTotal.setText("Valor total: " + formatearPrecio(valorTotal));
    }

    private void mostrarDetalle(Disco disco) {
        imgPortada.setImage(null);
        if (disco == null) {
            lblDetalle.setText("Selecciona un disco de la tabla para ver su detalle.");
            lblEstado.setText("");
            btnAvanzar.setText("Avanzar estado");
            btnAvanzar.setDisable(true);
            return;
        }

        Cliente cliente = disco.getCliente();
        String detalle = disco.getCodigo() + " - " + disco.getTipo()
                + "\n" + disco.getCancion() + ", " + disco.getArtista() + " (" + disco.getAnioLanzamiento() + ")"
                + "\nCliente: " + cliente.getNombre() + " (" + cliente.getRut() + ")"
                + "\nTeléfono: " + cliente.getTelefono();

        if (disco instanceof Vinilo) {
            Vinilo vinilo = (Vinilo) disco;
            detalle += "\nSello: " + vinilo.getSello()
                    + "\nEdición limitada: " + siNo(vinilo.isEdicionLimitada())
                    + "  |  Firmado: " + siNo(vinilo.isFirmado());
        }
        if (disco instanceof CD) {
            CD cd = (CD) disco;
            detalle += "\nDiscos: " + cd.getCantidadDiscos() + "  |  Edición: " + cd.getEdicion();
        }
        if (disco instanceof Coleccionable) {
            Coleccionable coleccionable = (Coleccionable) disco;
            detalle += "\nDe colección: " + siNo(coleccionable.esDeColeccion());
        }
        detalle += "\nPrecio: " + formatearPrecio(disco.calcularPrecio());
        lblDetalle.setText(detalle);

        lblEstado.setText("Estado: " + disco.getEstado());
        String siguiente = disco.getSiguienteEstado();
        if (siguiente == null) {
            btnAvanzar.setText("Disco entregado");
            btnAvanzar.setDisable(true);
        } else {
            btnAvanzar.setText("Pasar a " + siguiente);
            btnAvanzar.setDisable(false);
        }

        Path ruta = discoRepository.obtenerPortada(disco);
        if (Files.exists(ruta)) {
            imgPortada.setImage(cargarImagen(ruta));
        }
    }

    private Image cargarImagen(Path ruta) {
        try (InputStream entrada = Files.newInputStream(ruta)) {
            return new Image(entrada);
        } catch (IOException e) {
            return null;
        }
    }

    private String siNo(boolean valor) {
        if (valor) {
            return "Sí";
        }
        return "No";
    }

    private String describir(Disco disco) {
        return disco.getCodigo() + " " + disco.getCancion() + " (" + disco.getTipo() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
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
