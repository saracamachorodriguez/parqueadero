package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Tarifa
// SOLID-D: los servicios dependen de esta abstracción
import com.parqueadero.model.Tarifa;
import com.parqueadero.model.enums.TipoVehiculo;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad Tarifa.
 */
public interface ITarifaRepository {

    /** Retorna la tarifa activa para un tipo de vehículo dado. */
    Optional<Tarifa> findActivaByTipo(TipoVehiculo tipo);

    /** Retorna todas las tarifas registradas. */
    List<Tarifa> findAll();

    /** Persiste una nueva tarifa. */
    void save(Tarifa tarifa);

    /** Actualiza una tarifa existente. */
    void update(Tarifa tarifa);
}
