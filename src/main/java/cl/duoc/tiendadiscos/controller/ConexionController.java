package cl.duoc.tiendadiscos.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ConexionController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtContrasena;
    @FXML private Button btnConectar;
    @FXML private Label lblMensaje;

    private boolean aceptado;
    private String usuario;
    private String contrasena;

    public void iniciar(String usuarioActual, String mensajeError) {
        txtUsuario.setText(usuarioActual);
        if (mensajeError != null) {
            mostrarError(mensajeError);
        }
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    @FXML
    private void onConectar() {
        if (txtUsuario.getText().isBlank()) {
            mostrarError("Escribe el usuario de MySQL.");
            return;
        }
        usuario = txtUsuario.getText().trim();
        contrasena = txtContrasena.getText();
        aceptado = true;
        cerrarVentana();
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnConectar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
