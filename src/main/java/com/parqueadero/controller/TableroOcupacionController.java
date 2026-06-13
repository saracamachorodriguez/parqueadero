package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista del tablero de ocupación en tiempo real
// SOLID-D: depende de interfaces de servicio y repositorio
import com.parqueadero.model.Configuracion;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.impl.ConfiguracionRepositoryImpl;
import com.parqueadero.repository.impl.RegistroRepositoryImpl;
import com.parqueadero.service.IConfiguracionService;
import com.parqueadero.service.impl.ConfiguracionServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controlador del tablero de ocupación en tiempo real.
 * Se actualiza automáticamente cada 30 segundos.
 */
public class TableroOcupacionController implements Initializable {

    @FXML private Label       lblTotal;
    @FXML private Label       lblOcupados;
    @FXML private Label       lblDisponibles;
    @FXML private Label       lblPorcentaje;
    @FXML private ProgressBar progressOcupacion;

    @FXML private Label       lblCapCarros;
    @FXML private Label       lblOcupCarros;
    @FXML private Label       lblDispCarros;
    @FXML private ProgressBar progressCarros;

    @FXML private Label       lblCapMotos;
    @FXML private Label       lblOcupMotos;
    @FXML private Label       lblDispMotos;
    @FXML private ProgressBar progressMotos;

    @FXML private Label       lblCapBici;
    @FXML private Label       lblOcupBici;
    @FXML private Label       lblDispBici;
    @FXML private ProgressBar progressBici;

    private final IConfiguracionService  configService;
    private final RegistroRepositoryImpl registroRepo;
    private ScheduledExecutorService scheduler;

    public TableroOcupacionController() {
        configService = new ConfiguracionServiceImpl(new ConfiguracionRepositoryImpl());
        registroRepo  = new RegistroRepositoryImpl();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        actualizarTablero();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(
                () -> Platform.runLater(this::actualizarTablero), 30, 30, TimeUnit.SECONDS);

        lblTotal.sceneProperty().addListener((obs, old, scene) -> {
            if (scene == null && scheduler != null) scheduler.shutdown();
        });
    }

    @FXML
    private void handleRefrescar() { actualizarTablero(); }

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

    private void actualizarTablero() {
        try {
            Configuracion config = configService.getConfiguracion();
            int capCarros = config.getCapacidadCarros();
            int capMotos  = config.getCapacidadMotos();
            int capBici   = config.getCapacidadBicicletas();
            int capTotal  = config.getCapacidadTotal();

            int ocCarros = registroRepo.countActivosByTipo(TipoVehiculo.CARRO);
            int ocMotos  = registroRepo.countActivosByTipo(TipoVehiculo.MOTO);
            int ocBici   = registroRepo.countActivosByTipo(TipoVehiculo.BICICLETA);
            int ocTotal  = ocCarros + ocMotos + ocBici;

            // General
            lblTotal.setText(String.valueOf(capTotal));
            lblOcupados.setText(String.valueOf(ocTotal));
            lblDisponibles.setText(String.valueOf(capTotal - ocTotal));
            double pct = capTotal > 0 ? (double) ocTotal / capTotal : 0;
            lblPorcentaje.setText(String.format("%.1f%%", pct * 100));
            progressOcupacion.setProgress(pct);

            // Carros
            lblCapCarros.setText(String.valueOf(capCarros));
            lblOcupCarros.setText(String.valueOf(ocCarros));
            lblDispCarros.setText(String.valueOf(capCarros - ocCarros));
            progressCarros.setProgress(capCarros > 0 ? (double) ocCarros / capCarros : 0);

            // Motos
            lblCapMotos.setText(String.valueOf(capMotos));
            lblOcupMotos.setText(String.valueOf(ocMotos));
            lblDispMotos.setText(String.valueOf(capMotos - ocMotos));
            progressMotos.setProgress(capMotos > 0 ? (double) ocMotos / capMotos : 0);

            // Bicicletas
            lblCapBici.setText(String.valueOf(capBici));
            lblOcupBici.setText(String.valueOf(ocBici));
            lblDispBici.setText(String.valueOf(capBici - ocBici));
            progressBici.setProgress(capBici > 0 ? (double) ocBici / capBici : 0);

        } catch (Exception e) {
            lblTotal.setText("Error");
        }
    }
}
