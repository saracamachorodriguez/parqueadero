package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Configuracion
// SOLID-D: los servicios dependen de esta abstracción
import com.parqueadero.model.Configuracion;

/**
 * Contrato de acceso a datos para la entidad Configuracion (singleton en BD).
 */
public interface IConfiguracionRepository {

    /** Retorna la configuración global (siempre el primer registro). */
    Configuracion get();

    /** Actualiza la configuración global. */
    void update(Configuracion config);
}
