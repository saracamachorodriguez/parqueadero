package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista de reporte diario (solo ADMIN)
// SOLID-D: depende de IReporteService
import com.parqueadero.dto.ReporteDTO;
import com.parqueadero.model.Registro;
import com.parqueadero.repository.impl.RegistroRepositoryImpl;
import com.parqueadero.service.IReporteService;
import com.parqueadero.service.impl.ReporteServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de reporte diario (solo ADMIN).
 */
public class ReporteDiarioController implements Initializable {

    @FXML private DatePicker                   dpFecha;
    @FXML private HBox                         panelResumen;
    @FXML private HBox                         panelDesglose;
    @FXML private Label                        lblIngresos;
    @FXML private Label                        lblSalidas;
    @FXML private Label                        lblRecaudo;
    @FXML private Label                        lblOcupacion;
    @FXML private Label                        lblCarros;
    @FXML private Label                        lblMotos;
    @FXML private Label                        lblBicicletas;
    @FXML private Label                        lblRecaudoCarros;
    @FXML private Label                        lblRecaudoMotos;
    @FXML private Label                        lblRecaudoBicicletas;
    @FXML private TableView<Registro>          tablaDetalle;
    @FXML private TableColumn<Registro,String> colPlaca;
    @FXML private TableColumn<Registro,String> colTipo;
    @FXML private TableColumn<Registro,String> colEntrada;
    @FXML private TableColumn<Registro,String> colSalida;
    @FXML private TableColumn<Registro,String> colTiempo;
    @FXML private TableColumn<Registro,String> colValor;
    @FXML private TableColumn<Registro,String> colEstado;
    @FXML private TableColumn<Registro,String> colCajero;

    private final IReporteService reporteService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ReporteDiarioController() {
        reporteService = new ReporteServiceImpl(new RegistroRepositoryImpl());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dpFecha.setValue(LocalDate.now());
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
    }

    @FXML
    private void handleGenerar() {
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) { fecha = LocalDate.now(); dpFecha.setValue(fecha); }

        ReporteDTO reporte = reporteService.getReporteDiario(fecha);
        List<Registro> detalle = reporteService.getHistorial(null, fecha, null);

        lblIngresos.setText(String.valueOf(reporte.getTotalIngresos()));
        lblSalidas.setText(String.valueOf(reporte.getTotalSalidas()));
        lblRecaudo.setText(String.format("$ %,.0f", reporte.getRecaudoTotal()));
        lblOcupacion.setText(String.valueOf(reporte.getTotalIngresos()));

        lblCarros.setText(reporte.getIngresosCarros() + " ingresos");
        lblMotos.setText(reporte.getIngresosMotos() + " ingresos");
        lblBicicletas.setText(reporte.getIngresosBicicletas() + " ingresos");
        lblRecaudoCarros.setText(String.format("$ %,.0f", reporte.getRecaudoCarros()));
        lblRecaudoMotos.setText(String.format("$ %,.0f", reporte.getRecaudoMotos()));
        lblRecaudoBicicletas.setText(String.format("$ %,.0f", reporte.getRecaudoBicicletas()));

        tablaDetalle.setItems(FXCollections.observableArrayList(detalle));

        panelResumen.setVisible(true);
        panelDesglose.setVisible(true);
        tablaDetalle.setVisible(true);
    }

    @FXML
    private void handleVolver() {
        SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
    }
}
