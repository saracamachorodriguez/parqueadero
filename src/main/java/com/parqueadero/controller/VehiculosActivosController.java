package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista de vehículos activos
// SOLID-D: depende de IVehiculoService
import com.parqueadero.model.Registro;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IVehiculoService;
import com.parqueadero.service.ITarifaService;
import com.parqueadero.service.impl.*;
import com.parqueadero.util.SceneManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controlador de la pantalla de vehículos activos.
 * Se actualiza automáticamente cada 30 segundos.
 */
public class VehiculosActivosController implements Initializable {

    @FXML private TableView<Registro>               tablaActivos;
    @FXML private TableColumn<Registro, String>     colPlaca;
    @FXML private TableColumn<Registro, String>     colTipo;
    @FXML private TableColumn<Registro, String>     colEspacio;
    @FXML private TableColumn<Registro, String>     colEntrada;
    @FXML private TableColumn<Registro, String>     colTiempo;
    @FXML private TableColumn<Registro, String>     colCajero;
    @FXML private TableColumn<Registro, String>     colValorAcum;
    @FXML private Label                             lblConteo;

    private final IVehiculoService vehiculoService;
    private final ITarifaService   tarifaService;
    private ScheduledExecutorService scheduler;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public VehiculosActivosController() {
        var registroRepo  = new RegistroRepositoryImpl();
        var vehiculoRepo  = new VehiculoRepositoryImpl();
        var espacioRepo   = new EspacioRepositoryImpl();
        var usuarioRepo   = new UsuarioRepositoryImpl();
        var tarifaRepo    = new TarifaRepositoryImpl();
        var configRepo    = new ConfiguracionRepositoryImpl();
        tarifaService     = new TarifaServiceImpl(tarifaRepo);
        var configService = new ConfiguracionServiceImpl(configRepo);
        vehiculoService   = new VehiculoServiceImpl(vehiculoRepo, registroRepo, espacioRepo,
                                                     usuarioRepo, tarifaService, configService);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colPlaca.setCellValueFactory(c  -> new javafx.beans.property.SimpleStringProperty(c.getValue().getVehiculo().getPlaca()));
        colTipo.setCellValueFactory(c   -> new javafx.beans.property.SimpleStringProperty(c.getValue().getVehiculo().getTipo().name()));
        colEspacio.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getEspacio() != null ? c.getValue().getEspacio().getNombre() : "—"));
        colEntrada.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getHoraEntrada().format(FMT)));
        colTiempo.setCellValueFactory(c -> {
            Duration d = Duration.between(c.getValue().getHoraEntrada(), LocalDateTime.now());
            return new javafx.beans.property.SimpleStringProperty(d.toHours() + "h " + d.toMinutesPart() + "m");
        });
        colCajero.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getUsuarioRegistro().getNombre()));
        colValorAcum.setCellValueFactory(c -> {
            double v = tarifaService.calcularValor(c.getValue().getVehiculo().getTipo(),
                    c.getValue().getHoraEntrada(), LocalDateTime.now());
            return new javafx.beans.property.SimpleStringProperty(String.format("$%,.0f", v));
        });

        cargarDatos();
        // Auto-actualización cada 30 segundos
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> Platform.runLater(this::cargarDatos), 30, 30, TimeUnit.SECONDS);

        // Limpiar scheduler al cerrar escena
        tablaActivos.sceneProperty().addListener((obs, old, scene) -> {
            if (scene == null && scheduler != null) scheduler.shutdown();
        });
    }

    @FXML
    private void handleRefrescar() { cargarDatos(); }

    @FXML
    private void handleVolver() {
        if (scheduler != null) scheduler.shutdown();
        var rol = SessionHolder.getUsuarioActual().getRol();
        if (rol.name().equals("ADMIN")) {
            SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
        } else {
            SceneManager.getInstance().cambiarEscena("/fxml/menuCajero.fxml", "Cajero", true);
        }
    }

    private void cargarDatos() {
        List<Registro> activos = vehiculoService.getVehiculosActivos();
        tablaActivos.setItems(FXCollections.observableArrayList(activos));
        tablaActivos.refresh();
        lblConteo.setText(activos.size() + " vehículo(s) activo(s)");
    }
}
