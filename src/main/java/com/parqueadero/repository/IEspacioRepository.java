package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Espacio
// SOLID-D: los servicios dependen de esta abstracción
import com.parqueadero.model.Espacio;
import com.parqueadero.model.enums.TipoVehiculo;

import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Espacio.
 */
public interface IEspacioRepository {

    /** Retorna espacios disponibles filtrados por tipo de vehículo. */
    List<Espacio> findDisponiblesByTipo(TipoVehiculo tipo);

    /** Retorna todos los espacios del parqueadero. */
    List<Espacio> findAll();

    /** Actualiza el estado de disponibilidad de un espacio. */
    void update(Espacio espacio);
}
