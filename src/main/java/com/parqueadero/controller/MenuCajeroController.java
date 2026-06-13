package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la navegación del menú del cajero
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del menú principal del cajero.
 */
public class MenuCajeroController implements Initializable {

    @FXML private Label lblBienvenida;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (SessionHolder.getUsuarioActual() != null) {
            lblBienvenida.setText("Bienvenido, " + SessionHolder.getUsuarioActual().getNombre());
        }
    }

    @FXML private void handleIngreso()  { nav("/fxml/registrarIngreso.fxml",  "Registrar Ingreso"); }
    @FXML private void handleSalida()   { nav("/fxml/registrarSalida.fxml",   "Registrar Salida"); }
    @FXML private void handleActivos()  { nav("/fxml/vehiculosActivos.fxml",  "Vehículos Activos"); }
    @FXML private void handleBuscar()   { nav("/fxml/buscarVehiculo.fxml",    "Buscar Vehículo"); }
    @FXML private void handleTablero()  { nav("/fxml/tableroOcupacion.fxml",   "Tablero de Ocupación"); }

    @FXML
    private void handleCerrarSesion() {
        SessionHolder.limpiar();
        SceneManager sm = SceneManager.getInstance();
        sm.getStage().setResizable(false);
        sm.cambiarEscena("/fxml/login.fxml", "Sistema de Parqueadero - Iniciar Sesión", false);
    }

    private void nav(String fxml, String titulo) {
        SceneManager.getInstance().cambiarEscena(fxml, titulo, true);
    }
}
