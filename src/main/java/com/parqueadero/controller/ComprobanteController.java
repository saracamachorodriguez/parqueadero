package com.parqueadero.controller;

// SOLID-S: este controlador solo gestiona la vista del comprobante de pago
import com.parqueadero.dto.ComprobanteDTO;
import com.parqueadero.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de comprobante de pago.
 */
public class ComprobanteController implements Initializable {

    @FXML private Label lblId;
    @FXML private Label lblPlaca;
    @FXML private Label lblTipo;
    @FXML private Label lblEspacio;
    @FXML private Label lblEntrada;
    @FXML private Label lblSalida;
    @FXML private Label lblTiempo;
    @FXML private Label lblCajeroReg;
    @FXML private Label lblCajeroSal;
    @FXML private Label lblTotal;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ComprobanteDTO dto = ComprobanteHolder.getComprobante();
        if (dto == null) return;

        lblId.setText(String.valueOf(dto.getRegistroId()));
        lblPlaca.setText(dto.getPlaca());
        lblTipo.setText(dto.getTipoVehiculo().name());
        lblEspacio.setText(dto.getEspacio());
        lblEntrada.setText(dto.getHoraEntrada() != null ? dto.getHoraEntrada().format(FMT) : "—");
        lblSalida.setText(dto.getHoraSalida()  != null ? dto.getHoraSalida().format(FMT)  : "—");
        lblTiempo.setText(dto.getTiempoTotal());
        lblCajeroReg.setText(dto.getCajeroRegistro());
        lblCajeroSal.setText(dto.getCajeroSalida());
        lblTotal.setText(String.format("$ %,.0f", dto.getValorPagado()));
    }

    @FXML
    private void handleImprimir() {
        SceneManager.getInstance().mostrarAlerta(
                "Impresión",
                "El comprobante ha sido enviado a impresión.\n" +
                "Placa: " + (ComprobanteHolder.getComprobante() != null
                        ? ComprobanteHolder.getComprobante().getPlaca() : ""),
                Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleVolver() {
        ComprobanteHolder.limpiar();
        var rol = SessionHolder.getUsuarioActual().getRol();
        if (rol.name().equals("ADMIN")) {
            SceneManager.getInstance().cambiarEscena("/fxml/menuAdmin.fxml", "Administrador", true);
        } else {
            SceneManager.getInstance().cambiarEscena("/fxml/menuCajero.fxml", "Cajero", true);
        }
    }
}
