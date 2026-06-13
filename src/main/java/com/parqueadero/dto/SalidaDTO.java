package com.parqueadero.dto;

// SOLID-S: esta clase solo transporta los datos necesarios para registrar una salida
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos requeridos para registrar la salida de un vehículo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalidaDTO {
    private Long registroId;
    private Long usuarioSalidaId;
    private String observacion;
}
