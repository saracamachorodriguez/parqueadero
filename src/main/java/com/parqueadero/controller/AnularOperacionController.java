package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la anulación de registros (solo ADMIN)
// SOLID-D: depende de IAdminService
import com.parqueadero.model.Registro;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IAdminService;
import com.parqueadero.service.IVehiculoService;
import com.parqueadero.service.ITarifaService;
import com.parqueadero.service.impl.*;
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de anulación de operaciones (solo ADMIN).
 */
public class AnularOperacionController implements Initializable {

    @FXML private TextField txtBuscarPlaca;
    @FXML private Label     lblBusquedaMsg;
    @FXML private VBox      panelDatos;
    @FXML private Label     lblId;
    @FXML private Label     lblPlaca;
    @FXML private Label     lblTipo;
    @FXML private Label     lblEstado;
    @FXML private Label     lblEntrada;
    @FXML private Label     lblSalida;
    @FXML private TextArea  txtMotivo;
    @FXML private Label     lblMsg;

    private final IAdminService    adminService;
    private final IVehiculoService vehiculoService;
    private Registro registroActual = null;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public AnularOperacionController() {
        var registroRepo  = new RegistroRepositoryImpl();
        var vehiculoRepo  = new VehiculoRepositoryImpl();
        var espacioRepo   = new EspacioRepositoryImpl();
        var usuarioRepo   = new UsuarioRepositoryImpl();
        var tarifaRepo    = new TarifaRepositoryImpl();
        var configRepo    = new ConfiguracionRepositoryImpl();
        ITarifaService tarifaService = new TarifaServiceImpl(tarifaRepo);
        var configService = new ConfiguracionServiceImpl(configRepo);
        vehiculoService   = new VehiculoServiceImpl(vehiculoRepo, registroRepo, espacioRepo,
                                                     usuarioRepo, tarifaService, configService);
        adminService      = new AdminServiceImpl(usuarioRepo, configRepo, registroRepo);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        panelDatos.setVisible(false);
        txtBuscarPlaca.textProperty().addListener((obs, o, n) -> {
            if (n != null && !n.equals(n.toUpperCase())) txtBuscarPlaca.setText(n.toUpperCase());
        });
    }

    @FXML
    private void handleBuscar() {
        lblBusquedaMsg.setText("");
        panelDatos.setVisible(false);
        String placa = txtBuscarPlaca.getText().trim();
        if (placa.isEmpty()) { lblBusquedaMsg.setText("Ingrese una placa."); return; }

        Optional<Registro> opt = vehiculoService.buscarPorPlaca(placa);
        if (opt.isEmpty()) {
            // Buscar en historial (último registro no anulado)
            var todos = new RegistroRepositoryImpl().findByPlaca(placa);
            opt = todos.stream()
                    .filter(r -> r.getEstado().name().equals("FINALIZADO"))
                    .findFirst();
        }

        if (opt.isEmpty()) {
            lblBusquedaMsg.setText("No se encontró ningún registro para: " + placa);
            return;
        }

        registroActual = opt.get();
        mostrarDatos(registroActual);
    }

    private void mostrarDatos(Registro r) {
        lblId.setText(String.valueOf(r.getId()));
        lblPlaca.setText(r.getVehiculo().getPlaca());
        lblTipo.setText(r.getVehiculo().getTipo().name());
        lblEstado.setText(r.getEstado().name());
        lblEntrada.setText(r.getHoraEntrada().format(FMT));
        lblSalida.setText(r.getHoraSalida() != null ? r.getHoraSalida().format(FMT) : "—");
        txtMotivo.clear();
        lblMsg.setText("");
        panelDatos.setVisible(true);
    }

    @FXML
    private void handleAnular() {
        if (registroActual == null) return;
        String motivo = txtMotivo.getText().trim();
        if (motivo.isEmpty()) {
            error("El motivo de anulación es obligatorio.");
            return;
        }
        try {
            adminService.anularRegistro(registroActual.getId(), motivo,
                    SessionHolder.getUsuarioActual().getId());
            lblMsg.setStyle("-fx-text-fill:#2e7d32;-fx-font-weight:bold;");
            lblMsg.setText("Registro " + registroActual.getId() + " anulado exitosamente.");
            panelDatos.setVisible(false);
            registroActual = null;
            txtBuscarPlaca.clear();
        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void handleVolver() {
        SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
    }

    private void error(String msg) {
        lblMsg.setStyle("-fx-text-fill:#c62828;-fx-font-weight:bold;");
        lblMsg.setText(msg);
    }
}
