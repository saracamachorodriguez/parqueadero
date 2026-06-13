package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de configuración global
// SOLID-D: los servicios dependientes usan esta abstracción, no la implementación concreta
import com.parqueadero.model.Configuracion;

/**
 * Contrato de lógica de negocio para la configuración global del parqueadero.
 */
public interface IConfiguracionService {

    /** Retorna la configuración global actual del parqueadero. */
    Configuracion getConfiguracion();

    /** Actualiza la configuración global validando coherencia de capacidades. */
    void actualizarConfiguracion(Configuracion config);
}
