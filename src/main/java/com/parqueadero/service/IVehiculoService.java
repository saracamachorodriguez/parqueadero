package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de gestión de vehículos en el parqueadero
// SOLID-D: los controladores dependen de esta abstracción
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.TipoVehiculo;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de lógica de negocio para el ciclo de ingreso y salida de vehículos.
 */
public interface IVehiculoService {

    /**
     * Registra el ingreso de un vehículo: crea o reutiliza el Vehiculo,
     * ocupa el espacio y crea el Registro ACTIVO.
     */
    void registrarIngreso(String placa, TipoVehiculo tipo, Long espacioId, Long usuarioId);

    /**
     * Registra la salida: calcula el valor, actualiza el Registro a FINALIZADO,
     * libera el espacio.
     */
    void registrarSalida(Long registroId, Long usuarioId);

    /** Retorna todos los registros con estado ACTIVO. */
    List<Registro> getVehiculosActivos();

    /** Busca el registro ACTIVO de un vehículo por su placa. */
    Optional<Registro> buscarPorPlaca(String placa);

    /** Verifica si aún hay capacidad disponible para un tipo de vehículo. */
    boolean hayCapacidadDisponible(TipoVehiculo tipo);
}
