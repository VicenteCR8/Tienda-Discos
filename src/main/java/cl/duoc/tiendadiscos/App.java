package cl.duoc.tiendadiscos;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
import cl.duoc.tiendadiscos.controller.ConexionController;
import cl.duoc.tiendadiscos.controller.MainController;
import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.dao.impl.ClienteDAOImpl;
import cl.duoc.tiendadiscos.dao.impl.DiscoDAOImpl;
import cl.duoc.tiendadiscos.repository.ClienteRepository;
import cl.duoc.tiendadiscos.repository.DatosEjemplo;
import cl.duoc.tiendadiscos.repository.DiscoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        boolean conectado = prepararBaseDeDatos();
        if (!conectado) {
            conectado = pedirConexion();
        }

        DiscoDAO discoDao = new DiscoDAOImpl();
        ClienteDAO clienteDao = new ClienteDAOImpl();
        DiscoRepository discoRepository = new DiscoRepository(discoDao, clienteDao);
        ClienteRepository clienteRepository = new ClienteRepository(clienteDao, discoDao);

        if (conectado) {
            try {
                new DatosEjemplo(clienteDao, discoDao).cargarSiEstaVacia();
            } catch (PersistenciaException e) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Datos de ejemplo");
                alerta.setHeaderText("No fue posible cargar los datos de ejemplo.");
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
            }
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.iniciar(discoRepository, clienteRepository);

        stage.setTitle("Disquería Surco - Reservas de música");
        stage.setScene(scene);
        stage.show();
    }

    private boolean prepararBaseDeDatos() {
        try {
            ConexionBD.crearBaseDeDatos();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean pedirConexion() throws IOException {
        String mensajeError = null;
        while (true) {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/conexion-view.fxml"));
            Stage ventana = new Stage();
            ventana.setTitle("Conexión a MySQL");
            ventana.setScene(new Scene(loader.load()));
            ConexionController controller = loader.getController();
            controller.iniciar(ConexionBD.getUsuario(), mensajeError);
            ventana.showAndWait();

            if (!controller.isAceptado()) {
                return false;
            }
            try {
                ConexionBD.configurar(controller.getUsuario(), controller.getContrasena());
                ConexionBD.crearBaseDeDatos();
                return true;
            } catch (IllegalArgumentException e) {
                mensajeError = e.getMessage();
            } catch (SQLException e) {
                mensajeError = "No fue posible conectarse. Revisa el usuario, la contraseña y que el servicio MySQL esté iniciado.";
            }
        }
    }
}
