package cl.duoc.tiendadiscos;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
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
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DiscoDAO discoDao = new DiscoDAOImpl();
        ClienteDAO clienteDao = new ClienteDAOImpl();
        DiscoRepository discoRepository = new DiscoRepository(discoDao, clienteDao);
        ClienteRepository clienteRepository = new ClienteRepository(clienteDao, discoDao);

        try {
            ConexionBD.crearBaseDeDatos();
            new DatosEjemplo(clienteDao, discoDao).cargarSiEstaVacia();
        } catch (SQLException e) {
            mostrarError("No fue posible crear la base de datos.", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los datos de ejemplo.", e.getMessage());
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.iniciar(discoRepository, clienteRepository);

        stage.setTitle("Disquería Surco - Reservas de música");
        stage.getIcons().add(new Image(App.class.getResource("view/icono.png").toString()));
        stage.setScene(scene);
        stage.show();
    }

    private void mostrarError(String encabezado, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Base de datos");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }
}
