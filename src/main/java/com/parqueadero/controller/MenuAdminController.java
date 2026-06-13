package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la navegación del menú de administrador
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del menú principal del administrador.
 */
public class MenuAdminController implements Initializable {

    @FXML private Label lblBienvenida;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (SessionHolder.getUsuarioActual() != null) {
            lblBienvenida.setText("Bienvenido, " + SessionHolder.getUsuarioActual().getNombre());
        }
    }

    @FXML private void handleUsuarios()      { nav("/fxml/gestionUsuarios.fxml",         "Gestión de Usuarios"); }
    @FXML private void handleTarifas()       { nav("/fxml/gestionTarifas.fxml",          "Gestión de Tarifas"); }
    @FXML private void handleCapacidad()     { nav("/fxml/configuracionCapacidad.fxml",   "Configuración de Capacidad"); }
    @FXML private void handleHistorial()     { nav("/fxml/historial.fxml",                "Historial"); }
    @FXML private void handleReporteDiario() { nav("/fxml/reporteDiario.fxml",            "Reporte Diario"); }
    @FXML private void handleTablero()       { nav("/fxml/tableroOcupacion.fxml",          "Tablero de Ocupación"); }
    @FXML private void handleAnular()        { nav("/fxml/anularOperacion.fxml",           "Anular Operación"); }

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
