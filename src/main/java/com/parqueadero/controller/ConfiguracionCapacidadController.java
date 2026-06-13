package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la pantalla de configuración de capacidad (solo ADMIN)
// SOLID-D: depende de IAdminService
import com.parqueadero.model.Configuracion;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IAdminService;
import com.parqueadero.service.impl.AdminServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de configuración de capacidades (solo ADMIN).
 * Valida que la nueva capacidad no sea menor a los vehículos activos actuales.
 */
public class ConfiguracionCapacidadController implements Initializable {

    @FXML private TextField txtTotal;
    @FXML private TextField txtCarros;
    @FXML private TextField txtMotos;
    @FXML private TextField txtBicicletas;
    @FXML private Label     lblInfo;
    @FXML private Label     lblMsg;

    private final IAdminService     adminService;
    private final RegistroRepositoryImpl registroRepo;

    public ConfiguracionCapacidadController() {
        adminService  = new AdminServiceImpl(
                new UsuarioRepositoryImpl(),
                new ConfiguracionRepositoryImpl(),
                new RegistroRepositoryImpl());
        registroRepo  = new RegistroRepositoryImpl();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Configuracion config = adminService.getConfiguracion();
        txtTotal.setText(String.valueOf(config.getCapacidadTotal()));
        txtCarros.setText(String.valueOf(config.getCapacidadCarros()));
        txtMotos.setText(String.valueOf(config.getCapacidadMotos()));
        txtBicicletas.setText(String.valueOf(config.getCapacidadBicicletas()));
        actualizarInfo();
    }

    @FXML
    private void handleGuardar() {
        lblMsg.setText("");
        try {
            int total = Integer.parseInt(txtTotal.getText().trim());
            int carros = Integer.parseInt(txtCarros.getText().trim());
            int motos  = Integer.parseInt(txtMotos.getText().trim());
            int bicis  = Integer.parseInt(txtBicicletas.getText().trim());

            // Validar mínimos vs activos actuales
            int activosCarros = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.CARRO);
            int activosMotos  = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.MOTO);
            int activosBicis  = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.BICICLETA);

            if (carros < activosCarros) {
                error("Hay " + activosCarros + " carros activos. La capacidad no puede ser menor."); return;
            }
            if (motos < activosMotos) {
                error("Hay " + activosMotos + " motos activas. La capacidad no puede ser menor."); return;
            }
            if (bicis < activosBicis) {
                error("Hay " + activosBicis + " bicicletas activas. La capacidad no puede ser menor."); return;
            }
            if (carros + motos + bicis > total) {
                error("La suma de capacidades por tipo (" + (carros+motos+bicis) + ") supera el total (" + total + ")."); return;
            }

            Configuracion config = adminService.getConfiguracion();
            config.setCapacidadTotal(total);
            config.setCapacidadCarros(carros);
            config.setCapacidadMotos(motos);
            config.setCapacidadBicicletas(bicis);
            adminService.actualizarCapacidad(config);

            lblMsg.setStyle("-fx-text-fill:#2e7d32;-fx-font-weight:bold;");
            lblMsg.setText("Configuración guardada exitosamente.");
            actualizarInfo();
        } catch (NumberFormatException e) {
            error("Todos los campos deben ser números enteros positivos.");
        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void handleVolver() {
        SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
    }

    private void actualizarInfo() {
        try {
            int activosCarros = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.CARRO);
            int activosMotos  = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.MOTO);
            int activosBicis  = registroRepo.countActivosByTipo(com.parqueadero.model.enums.TipoVehiculo.BICICLETA);
            lblInfo.setText("Activos ahora — Carros: " + activosCarros + "  Motos: " + activosMotos + "  Bicicletas: " + activosBicis);
        } catch (Exception ignored) {}
    }

    private void error(String msg) {
        lblMsg.setStyle("-fx-text-fill:#c62828;-fx-font-weight:bold;");
        lblMsg.setText(msg);
    }
}
