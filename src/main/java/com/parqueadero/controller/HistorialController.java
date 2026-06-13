package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista de historial con filtros
// SOLID-D: depende de IReporteService
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.impl.RegistroRepositoryImpl;
import com.parqueadero.service.IReporteService;
import com.parqueadero.service.impl.ReporteServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de historial de registros con filtros.
 */
public class HistorialController implements Initializable {

    @FXML private TextField                    txtFiltroPlaca;
    @FXML private DatePicker                   dpFiltroFecha;
    @FXML private ComboBox<String>             cmbFiltroTipo;
    @FXML private TableView<Registro>          tablaHistorial;
    @FXML private TableColumn<Registro,String> colId;
    @FXML private TableColumn<Registro,String> colPlaca;
    @FXML private TableColumn<Registro,String> colTipo;
    @FXML private TableColumn<Registro,String> colEntrada;
    @FXML private TableColumn<Registro,String> colSalida;
    @FXML private TableColumn<Registro,String> colTiempo;
    @FXML private TableColumn<Registro,String> colValor;
    @FXML private TableColumn<Registro,String> colEstado;
    @FXML private TableColumn<Registro,String> colCajero;
    @FXML private Label                        lblConteo;

    private final IReporteService reporteService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public HistorialController() {
        reporteService = new ReporteServiceImpl(new RegistroRepositoryImpl());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(c      -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colPlaca.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getVehiculo().getPlaca()));
        colTipo.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getVehiculo().getTipo().name()));
        colEntrada.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraEntrada().format(FMT)));
        colSalida.setCellValueFactory(c  -> new SimpleStringProperty(
                c.getValue().getHoraSalida() != null ? c.getValue().getHoraSalida().format(FMT) : "—"));
        colTiempo.setCellValueFactory(c  -> {
            if (c.getValue().getHoraSalida() == null) return new SimpleStringProperty("En curso");
            Duration d = Duration.between(c.getValue().getHoraEntrada(), c.getValue().getHoraSalida());
            return new SimpleStringProperty(d.toHours() + "h " + d.toMinutesPart() + "m");
        });
        colValor.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getValorPagado() != null ? String.format("$%,.0f", c.getValue().getValorPagado()) : "—"));
        colEstado.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colCajero.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getUsuarioRegistro().getNombre()));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "CARRO", "MOTO", "BICICLETA"));
        cmbFiltroTipo.setValue("Todos");
        handleBuscar();
    }

    @FXML
    private void handleBuscar() {
        String placa   = txtFiltroPlaca.getText().trim();
        LocalDate fecha = dpFiltroFecha.getValue();
        String tipoStr = cmbFiltroTipo.getValue();
        TipoVehiculo tipo = (tipoStr == null || tipoStr.equals("Todos")) ? null
                : TipoVehiculo.valueOf(tipoStr);

        List<Registro> resultados = reporteService.getHistorial(
                placa.isEmpty() ? null : placa, fecha, tipo);
        tablaHistorial.setItems(FXCollections.observableArrayList(resultados));
        lblConteo.setText(resultados.size() + " registro(s) encontrado(s)");
    }

    @FXML
    private void handleLimpiar() {
        txtFiltroPlaca.clear();
        dpFiltroFecha.setValue(null);
        cmbFiltroTipo.setValue("Todos");
        handleBuscar();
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
