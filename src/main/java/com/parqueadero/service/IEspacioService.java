package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de espacios físicos
// SOLID-D: los controladores dependen de esta abstracción
import com.parqueadero.model.Espacio;
import com.parqueadero.model.enums.TipoVehiculo;

import java.util.List;

/**
 * Contrato de lógica de negocio para gestión de espacios del parqueadero.
 */
public interface IEspacioService {

    /** Retorna los espacios disponibles para un tipo de vehículo. */
    List<Espacio> getEspaciosDisponibles(TipoVehiculo tipo);

    /** Marca un espacio como disponible (libre). */
    void liberarEspacio(Long espacioId);

    /** Marca un espacio como no disponible (ocupado). */
    void ocuparEspacio(Long espacioId);
}
