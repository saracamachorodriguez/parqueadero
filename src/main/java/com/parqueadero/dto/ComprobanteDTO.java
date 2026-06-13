package com.parqueadero.dto;

// SOLID-S: esta clase solo transporta los datos del comprobante de pago hacia la vista
import com.parqueadero.model.enums.TipoVehiculo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO con todos los datos que se muestran en el comprobante de pago al cliente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComprobanteDTO {
    private Long registroId;
    private String placa;
    private TipoVehiculo tipoVehiculo;
    private String espacio;
    private LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    /** Tiempo total formateado: "2h 30m" */
    private String tiempoTotal;
    private double valorPagado;
    private String cajeroRegistro;
    private String cajeroSalida;
}
