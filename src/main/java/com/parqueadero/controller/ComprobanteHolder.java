package com.parqueadero.controller;

// SOLID-S: esta clase solo transfiere el DTO del comprobante entre controladores
import com.parqueadero.dto.ComprobanteDTO;

/**
 * Contenedor estático para pasar el ComprobanteDTO entre RegistrarSalidaController
 * y ComprobanteController sin acoplamiento directo.
 */
public final class ComprobanteHolder {

    private static ComprobanteDTO comprobante;

    private ComprobanteHolder() {}

    public static ComprobanteDTO getComprobante() { return comprobante; }
    public static void setComprobante(ComprobanteDTO dto) { comprobante = dto; }
    public static void limpiar() { comprobante = null; }
}
