package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista de tarifas (solo ADMIN)
// SOLID-D: depende de ITarifaService
import com.parqueadero.model.Tarifa;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.impl.TarifaRepositoryImpl;
import com.parqueadero.service.ITarifaService;
import com.parqueadero.service.impl.TarifaServiceImpl;
import com.parqueadero.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de gestión de tarifas (solo ADMIN).
 */
public class GestionTarifasController implements Initializable {

    @FXML private TableView<Tarifa>              tablaTarifas;
    @FXML private TableColumn<Tarifa, String>    colTipo;
    @FXML private TableColumn<Tarifa, String>    colValor;
    @FXML private TableColumn<Tarifa, String>    colActiva;
    @FXML private TableColumn<Tarifa, String>    colVigencia;
    @FXML private Label                          lblFormTitulo;
    @FXML private ComboBox<TipoVehiculo>         cmbTipo;
    @FXML private TextField                      txtValor;
    @FXML private CheckBox                       chkActiva;
    @FXML private Label                          lblMsg;

    private final ITarifaService tarifaService;
    private Tarifa tarifaEditando = null;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public GestionTarifasController() {
        tarifaService = new TarifaServiceImpl(new TarifaRepositoryImpl());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colTipo.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getTipoVehiculo().name()));
        colValor.setCellValueFactory(c   -> new SimpleStringProperty(String.format("$ %,.0f", c.getValue().getValorHora())));
        colActiva.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().isActiva() ? "Sí" : "No"));
        colVigencia.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaVigencia() != null ? c.getValue().getFechaVigencia().format(FMT) : "—"));
        cmbTipo.setItems(FXCollections.observableArrayList(TipoVehiculo.values()));
        cargarTarifas();
    }

    private void cargarTarifas() {
        tablaTarifas.setItems(FXCollections.observableArrayList(tarifaService.getTarifas()));
    }

    @FXML
    private void handleEditar() {
        Tarifa sel = tablaTarifas.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarMsg("Seleccione una tarifa para editar.", false); return; }
        tarifaEditando = sel;
        lblFormTitulo.setText("Editar Tarifa");
        cmbTipo.setValue(sel.getTipoVehiculo());
        txtValor.setText(String.valueOf(sel.getValorHora().intValue()));
        chkActiva.setSelected(sel.isActiva());
    }

    @FXML
    private void handleGuardar() {
        lblMsg.setText("");
        TipoVehiculo tipo = cmbTipo.getValue();
        String valorStr = txtValor.getText().trim();

        if (tipo == null)        { mostrarMsg("Seleccione el tipo de vehículo.", false); return; }
        if (valorStr.isEmpty())  { mostrarMsg("Ingrese el valor por hora.", false); return; }

        double valor;
        try { valor = Double.parseDouble(valorStr); }
        catch (NumberFormatException e) { mostrarMsg("El valor debe ser un número.", false); return; }
        if (valor <= 0) { mostrarMsg("El valor debe ser mayor a cero.", false); return; }

        try {
            if (tarifaEditando == null) {
                Tarifa nueva = Tarifa.builder()
                        .tipoVehiculo(tipo).valorHora(valor).activa(chkActiva.isSelected()).build();
                tarifaService.guardarTarifa(nueva);
                mostrarMsg("Tarifa creada para " + tipo, true);
            } else {
                tarifaEditando.setTipoVehiculo(tipo);
                tarifaEditando.setValorHora(valor);
                tarifaEditando.setActiva(chkActiva.isSelected());
                tarifaService.actualizarTarifa(tarifaEditando);
                mostrarMsg("Tarifa actualizada para " + tipo, true);
            }
            handleLimpiar();
            cargarTarifas();
        } catch (Exception e) {
            mostrarMsg(e.getMessage(), false);
        }
    }

    @FXML
    private void handleLimpiar() {
        tarifaEditando = null;
        lblFormTitulo.setText("Nueva Tarifa");
        cmbTipo.setValue(null);
        txtValor.clear();
        chkActiva.setSelected(true);
        lblMsg.setText("");
    }

    @FXML
    private void handleVolver() {
        SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
    }

    private void mostrarMsg(String msg, boolean exito) {
        lblMsg.setStyle(exito ? "-fx-text-fill:#2e7d32;-fx-font-weight:bold;"
                               : "-fx-text-fill:#c62828;-fx-font-weight:bold;");
        lblMsg.setText(msg);
    }
}
