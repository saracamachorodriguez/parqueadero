package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona los eventos de la vista registrarSalida
// SOLID-D: depende de interfaces de servicio
import com.parqueadero.dto.ComprobanteDTO;
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.EstadoRegistro;
import com.parqueadero.repository.impl.*;
import com.parqueadero.service.IVehiculoService;
import com.parqueadero.service.ITarifaService;
import com.parqueadero.service.impl.*;
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de registro de salida de vehículos.
 */
public class RegistrarSalidaController implements Initializable {

    @FXML private TextField txtBuscarPlaca;
    @FXML private Label     lblBusquedaMsg;
    @FXML private javafx.scene.layout.VBox panelDatos;
    @FXML private Label     lblPlaca;
    @FXML private Label     lblTipo;
    @FXML private Label     lblEspacio;
    @FXML private Label     lblHoraEntrada;
    @FXML private Label     lblTiempo;
    @FXML private Label     lblValor;
    @FXML private TextArea  txtObservacion;
    @FXML private Label     lblMensaje;

    private final IVehiculoService vehiculoService;
    private final ITarifaService   tarifaService;
    private Registro registroActual;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public RegistrarSalidaController() {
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
            lblBusquedaMsg.setText("No se encontró un registro activo para la placa: " + placa);
            return;
        }
        registroActual = opt.get();
        mostrarDatos();
    }

    private void mostrarDatos() {
        Registro r = registroActual;
        lblPlaca.setText(r.getVehiculo().getPlaca());
        lblTipo.setText(r.getVehiculo().getTipo().name());
        lblEspacio.setText(r.getEspacio() != null ? r.getEspacio().getNombre() : "Sin espacio asignado");
        lblHoraEntrada.setText(r.getHoraEntrada().format(FMT));

        LocalDateTime ahora = LocalDateTime.now();
        Duration dur = Duration.between(r.getHoraEntrada(), ahora);
        long horas = dur.toHours();
        long min   = dur.toMinutesPart();
        lblTiempo.setText(horas + "h " + min + "m");

        double valor = tarifaService.calcularValor(r.getVehiculo().getTipo(), r.getHoraEntrada(), ahora);
        lblValor.setText(String.format("$ %,.0f", valor));

        panelDatos.setVisible(true);
        lblMensaje.setText("");
    }

    @FXML
    private void handleConfirmar() {
        if (registroActual == null) return;
        try {
            registroActual.setObservacion(txtObservacion.getText());
            vehiculoService.registrarSalida(registroActual.getId(),
                    SessionHolder.getUsuarioActual().getId());

            // Recargar registro actualizado para el comprobante
            var registros = new RegistroRepositoryImpl().findAll();
            Registro finalReg = registros.stream()
                    .filter(r -> r.getId().equals(registroActual.getId()))
                    .findFirst().orElse(registroActual);

            Duration dur = Duration.between(finalReg.getHoraEntrada(), finalReg.getHoraSalida());
            ComprobanteDTO dto = ComprobanteDTO.builder()
                    .registroId(finalReg.getId())
                    .placa(finalReg.getVehiculo().getPlaca())
                    .tipoVehiculo(finalReg.getVehiculo().getTipo())
                    .espacio(finalReg.getEspacio() != null ? finalReg.getEspacio().getNombre() : "—")
                    .horaEntrada(finalReg.getHoraEntrada())
                    .horaSalida(finalReg.getHoraSalida())
                    .tiempoTotal(dur.toHours() + "h " + dur.toMinutesPart() + "m")
                    .valorPagado(finalReg.getValorPagado())
                    .cajeroRegistro(finalReg.getUsuarioRegistro().getNombre())
                    .cajeroSalida(finalReg.getUsuarioSalida() != null ? finalReg.getUsuarioSalida().getNombre() : "—")
                    .build();

            ComprobanteHolder.setComprobante(dto);
            SceneManager.getInstance().cambiarEscena("/fxml/comprobante.fxml", "Comprobante de Pago", true);

        } catch (Exception e) {
            lblMensaje.setStyle("-fx-text-fill:#c62828;-fx-font-weight:bold;");
            lblMensaje.setText("Error: " + e.getMessage());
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
