package cl.duoc.tiendadiscos;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
import cl.duoc.tiendadiscos.controller.MainController;
import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.impl.ClienteDAOImpl;
import cl.duoc.tiendadiscos.dao.impl.DiscoDAOImpl;
import cl.duoc.tiendadiscos.repository.ClienteRepository;
import cl.duoc.tiendadiscos.repository.DiscoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            ConexionBD.crearBaseDeDatos();
        } catch (SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Base de datos");
            alerta.setHeaderText("No fue posible conectarse a MySQL.");
            alerta.setContentText("Revisa que el servicio MySQL esté iniciado y que el usuario y la contraseña "
                    + "de ConexionBD sean correctos.\n\nDetalle: " + e.getMessage());
            alerta.showAndWait();
        }

        DiscoDAO discoDao = new DiscoDAOImpl();
        ClienteDAO clienteDao = new ClienteDAOImpl();
        DiscoRepository discoRepository = new DiscoRepository(discoDao, clienteDao);
        ClienteRepository clienteRepository = new ClienteRepository(clienteDao, discoDao);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.iniciar(discoRepository, clienteRepository);

        stage.setTitle("Disquería Surco - Reservas de música");
        stage.setScene(scene);
        stage.show();
    }
}
