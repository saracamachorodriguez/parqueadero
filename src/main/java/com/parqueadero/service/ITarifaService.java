package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de tarifas
// SOLID-D: los controladores dependen de esta abstracción
import com.parqueadero.model.Tarifa;
import com.parqueadero.model.enums.TipoVehiculo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrato de lógica de negocio para gestión y cálculo de tarifas.
 */
public interface ITarifaService {

    /**
     * Calcula el valor a cobrar según tipo de vehículo y tiempo transcurrido.
     * Usa la tarifa activa vigente para ese tipo.
     */
    double calcularValor(TipoVehiculo tipo, LocalDateTime entrada, LocalDateTime salida);

    /** Retorna todas las tarifas registradas. */
    List<Tarifa> getTarifas();

    /** Persiste una nueva tarifa. */
    void guardarTarifa(Tarifa tarifa);

    /** Actualiza una tarifa existente. */
    void actualizarTarifa(Tarifa tarifa);
}
