package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la búsqueda de vehículos por placa
// SOLID-D: depende de IVehiculoService y IRegistroRepository
import com.parqueadero.model.Registro;
import com.parqueadero.repository.IRegistroRepository;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IVehiculoService;
import com.parqueadero.service.impl.*;
import com.parqueadero.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de búsqueda de vehículo por placa.
 */
public class BuscarVehiculoController implements Initializable {

    @FXML private TextField  txtPlaca;
    @FXML private Label      lblMsg;
    @FXML private VBox       panelEstado;
    @FXML private Label      lblEstadoTitulo;
    @FXML private Label      lblPlaca;
    @FXML private Label      lblTipo;
    @FXML private Label      lblEstado;
    @FXML private Label      lblEntrada;
    @FXML private VBox       panelHistorial;
    @FXML private TableView<Registro>           tablaHistorial;
    @FXML private TableColumn<Registro,String>  colFecha;
    @FXML private TableColumn<Registro,String>  colEntradaH;
    @FXML private TableColumn<Registro,String>  colSalidaH;
    @FXML private TableColumn<Registro,String>  colTiempoH;
    @FXML private TableColumn<Registro,String>  colValorH;
    @FXML private TableColumn<Registro,String>  colEstadoH;

    private final IVehiculoService   vehiculoService;
    private final IRegistroRepository registroRepository;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public BuscarVehiculoController() {
        var registroRepo  = new RegistroRepositoryImpl();
        var vehiculoRepo  = new VehiculoRepositoryImpl();
        var espacioRepo   = new EspacioRepositoryImpl();
        var usuarioRepo   = new UsuarioRepositoryImpl();
        var tarifaRepo    = new TarifaRepositoryImpl();
        var configRepo    = new ConfiguracionRepositoryImpl();
        var tarifaService = new TarifaServiceImpl(tarifaRepo);
        var configService = new ConfiguracionServiceImpl(configRepo);
        vehiculoService    = new VehiculoServiceImpl(vehiculoRepo, registroRepo, espacioRepo,
                                                      usuarioRepo, tarifaService, configService);
        registroRepository = registroRepo;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        panelEstado.setVisible(false);
        panelHistorial.setVisible(false);
        txtPlaca.textProperty().addListener((obs, o, n) -> {
            if (n != null && !n.equals(n.toUpperCase())) txtPlaca.setText(n.toUpperCase());
        });
        colFecha.setCellValueFactory(c     -> new SimpleStringProperty(c.getValue().getHoraEntrada().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colEntradaH.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getHoraEntrada().format(FMT)));
        colSalidaH.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getHoraSalida() != null ? c.getValue().getHoraSalida().format(FMT) : "—"));
        colTiempoH.setCellValueFactory(c   -> {
            if (c.getValue().getHoraSalida() == null) return new SimpleStringProperty("En curso");
            Duration d = Duration.between(c.getValue().getHoraEntrada(), c.getValue().getHoraSalida());
            return new SimpleStringProperty(d.toHours() + "h " + d.toMinutesPart() + "m");
        });
        colValorH.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getValorPagado() != null ? String.format("$%,.0f", c.getValue().getValorPagado()) : "—"));
        colEstadoH.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getEstado().name()));
    }

    @FXML
    private void handleBuscar() {
        lblMsg.setText("");
        panelEstado.setVisible(false);
        panelHistorial.setVisible(false);
        String placa = txtPlaca.getText().trim();
        if (placa.isEmpty()) { lblMsg.setText("Ingrese una placa."); return; }

        Optional<Registro> activo = vehiculoService.buscarPorPlaca(placa);
        if (activo.isPresent()) {
            Registro r = activo.get();
            lblEstadoTitulo.setText("Estado: ACTIVO en el parqueadero");
            lblPlaca.setText(r.getVehiculo().getPlaca());
            lblTipo.setText(r.getVehiculo().getTipo().name());
            lblEstado.setText(r.getEstado().name());
            lblEntrada.setText(r.getHoraEntrada().format(FMT));
            panelEstado.setVisible(true);
        } else {
            lblEstadoTitulo.setText("Estado: No se encuentra actualmente en el parqueadero");
            panelEstado.setVisible(true);
            lblPlaca.setText(placa);
            lblTipo.setText("—");
            lblEstado.setText("FUERA");
            lblEntrada.setText("—");
        }

        List<Registro> historial = registroRepository.findByPlaca(placa);
        if (!historial.isEmpty()) {
            tablaHistorial.setItems(FXCollections.observableArrayList(historial));
            panelHistorial.setVisible(true);
        }
        if (historial.isEmpty() && activo.isEmpty()) {
            lblMsg.setText("No se encontraron registros para la placa: " + placa);
        }
    }

    @FXML
    private void handleVolver() {
        var rol = SessionHolder.getUsuarioActual().getRol();
        if (rol.name().equals("ADMIN")) {
            SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
        } else {
            SceneManager.getInstance().cambiarEscena("/fxml/menuCajero.fxml", "Cajero", true);
        }
    }
}
