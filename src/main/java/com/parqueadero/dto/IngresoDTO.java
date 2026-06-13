package com.parqueadero.dto;

// SOLID-S: esta clase solo transporta los datos necesarios para registrar un ingreso
import com.parqueadero.model.enums.TipoVehiculo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos requeridos para registrar el ingreso de un vehículo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngresoDTO {
    private String placa;
    private TipoVehiculo tipoVehiculo;
    private Long espacioId;
    private Long usuarioId;
    private String observacion;
}
