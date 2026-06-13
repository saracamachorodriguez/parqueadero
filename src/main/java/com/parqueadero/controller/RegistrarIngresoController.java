package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona los eventos de la vista registrarIngreso
// SOLID-D: depende de interfaces de servicio, no de implementaciones concretas
import com.parqueadero.model.Configuracion;
import com.parqueadero.model.Espacio;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IConfiguracionService;
import com.parqueadero.service.IEspacioService;
import com.parqueadero.service.IVehiculoService;
import com.parqueadero.service.impl.*;
import com.parqueadero.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de registro de ingreso de vehículos.
 */
public class RegistrarIngresoController implements Initializable {

    @FXML private TextField              txtPlaca;
    @FXML private ComboBox<TipoVehiculo> cmbTipo;
    @FXML private ComboBox<Espacio>      cmbEspacio;
    @FXML private Label                  lblCupos;
    @FXML private Label                  lblMensaje;
    @FXML private Label                  lblCuposCarros;
    @FXML private Label                  lblCuposMotos;
    @FXML private Label                  lblCuposBicicletas;

    private final IVehiculoService       vehiculoService;
    private final IEspacioService        espacioService;
    private final IConfiguracionService  configService;

    public RegistrarIngresoController() {
        var registroRepo   = new RegistroRepositoryImpl();
        var vehiculoRepo   = new VehiculoRepositoryImpl();
        var espacioRepo    = new EspacioRepositoryImpl();
        var usuarioRepo    = new UsuarioRepositoryImpl();
        var tarifaRepo     = new TarifaRepositoryImpl();
        var configRepo     = new ConfiguracionRepositoryImpl();
        var tarifaService  = new TarifaServiceImpl(tarifaRepo);
        configService      = new ConfiguracionServiceImpl(configRepo);
        vehiculoService    = new VehiculoServiceImpl(vehiculoRepo, registroRepo, espacioRepo,
                                                     usuarioRepo, tarifaService, configService);
        espacioService     = new EspacioServiceImpl(espacioRepo);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoVehiculo.values()));
        // Mayúsculas automáticas en placa
        txtPlaca.textProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null && !nuevo.equals(nuevo.toUpperCase())) {
                txtPlaca.setText(nuevo.toUpperCase());
            }
        });
        actualizarCuposPanel();
    }

    /** Carga los espacios disponibles al seleccionar el tipo de vehículo. */
    @FXML
    private void handleTipoSeleccionado() {
        TipoVehiculo tipo = cmbTipo.getValue();
        if (tipo == null) return;
        List<Espacio> espacios = espacioService.getEspaciosDisponibles(tipo);
        cmbEspacio.setItems(FXCollections.observableArrayList(espacios));
        cmbEspacio.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Espacio e) {
                return e == null ? "" : e.getNombre();
            }
            @Override public Espacio fromString(String s) { return null; }
        });
        boolean hay = vehiculoService.hayCapacidadDisponible(tipo);
        lblCupos.setText(hay ? "Cupos disponibles para " + tipo : "SIN CUPOS para " + tipo);
        lblCupos.setStyle(hay ? "-fx-text-fill:#2e7d32;" : "-fx-text-fill:#c62828;-fx-font-weight:bold;");
    }

    @FXML
    private void handleRegistrar() {
        lblMensaje.setText("");
        String placa = txtPlaca.getText().trim();
        TipoVehiculo tipo = cmbTipo.getValue();
        Espacio espacio   = cmbEspacio.getValue();

        if (placa.isEmpty()) { error("La placa es obligatoria."); return; }
        if (tipo == null)     { error("Seleccione el tipo de vehículo."); return; }

        try {
            Long espacioId = espacio != null ? espacio.getId() : null;
            vehiculoService.registrarIngreso(placa, tipo, espacioId,
                    SessionHolder.getUsuarioActual().getId());
            lblMensaje.setStyle("-fx-text-fill:#2e7d32;-fx-font-weight:bold;");
            lblMensaje.setText("¡Ingreso registrado exitosamente para " + placa + "!");
            handleLimpiar();
            actualizarCuposPanel();
        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        txtPlaca.clear();
        cmbTipo.setValue(null);
        cmbEspacio.getItems().clear();
        lblCupos.setText("");
    }

    @FXML
    private void handleVolver() {
        volverAlMenu();
    }

    private void actualizarCuposPanel() {
        try {
            Configuracion c = configService.getConfiguracion();
            var registroRepo = new RegistroRepositoryImpl();
            int ocCarros = registroRepo.countActivosByTipo(TipoVehiculo.CARRO);
            int ocMotos  = registroRepo.countActivosByTipo(TipoVehiculo.MOTO);
            int ocBici   = registroRepo.countActivosByTipo(TipoVehiculo.BICICLETA);
            lblCuposCarros.setText((c.getCapacidadCarros() - ocCarros) + " / " + c.getCapacidadCarros());
            lblCuposMotos.setText((c.getCapacidadMotos() - ocMotos) + " / " + c.getCapacidadMotos());
            lblCuposBicicletas.setText((c.getCapacidadBicicletas() - ocBici) + " / " + c.getCapacidadBicicletas());
        } catch (Exception e) {
            lblCuposCarros.setText("—");
            lblCuposMotos.setText("—");
            lblCuposBicicletas.setText("—");
        }
    }

    private void error(String msg) {
        lblMensaje.setStyle("-fx-text-fill:#c62828;-fx-font-weight:bold;");
        lblMensaje.setText(msg);
    }

    private void volverAlMenu() {
        var rol = SessionHolder.getUsuarioActual().getRol();
        if (rol.name().equals("ADMIN")) {
            SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
        } else {
            SceneManager.getInstance().cambiarEscena("/fxml/menuCajero.fxml", "Cajero", true);
        }
    }
}
