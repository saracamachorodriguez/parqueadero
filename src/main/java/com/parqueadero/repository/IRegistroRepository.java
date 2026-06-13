package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Registro
// SOLID-D: los servicios dependen de esta abstracción
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.TipoVehiculo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad Registro.
 */
public interface IRegistroRepository {

    /** Persiste un nuevo registro de ingreso. */
    void save(Registro registro);

    /** Actualiza un registro existente (salida, anulación, etc.). */
    void update(Registro registro);

    /** Retorna todos los registros con estado ACTIVO. */
    List<Registro> findActivos();

    /** Busca el registro ACTIVO de un vehículo por su placa. */
    Optional<Registro> findActivoByPlaca(String placa);

    /** Retorna todos los registros históricos. */
    List<Registro> findAll();

    /** Retorna todos los registros (activos e históricos) de una placa. */
    List<Registro> findByPlaca(String placa);

    /** Retorna todos los registros cuya hora de entrada corresponde a una fecha. */
    List<Registro> findByFecha(LocalDate fecha);

    /** Cuenta cuántos registros están actualmente ACTIVOS. */
    int countActivos();

    /** Cuenta cuántos registros ACTIVOS corresponden a un tipo de vehículo. */
    int countActivosByTipo(TipoVehiculo tipo);
}
