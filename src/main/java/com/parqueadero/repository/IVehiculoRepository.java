package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Vehiculo
// SOLID-D: los servicios dependen de esta abstracción
import com.parqueadero.model.Vehiculo;

import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad Vehiculo.
 */
public interface IVehiculoRepository {

    /** Busca un vehículo por su placa (búsqueda exacta en mayúsculas). */
    Optional<Vehiculo> findByPlaca(String placa);

    /** Persiste un nuevo vehículo en la base de datos. */
    void save(Vehiculo vehiculo);
}
