package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona la configuración global del parqueadero
// SOLID-L: implementa IConfiguracionService sin romper el contrato
// SOLID-D: depende de IConfiguracionRepository, no de la implementación concreta
import com.parqueadero.model.Configuracion;
import com.parqueadero.repository.IConfiguracionRepository;
import com.parqueadero.service.IConfiguracionService;

/**
 * Implementación de IConfiguracionService.
 */
public class ConfiguracionServiceImpl implements IConfiguracionService {

    private final IConfiguracionRepository configuracionRepository;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public ConfiguracionServiceImpl(IConfiguracionRepository configuracionRepository) {
        this.configuracionRepository = configuracionRepository;
    }

    @Override
    public Configuracion getConfiguracion() {
        return configuracionRepository.get();
    }

    @Override
    public void actualizarConfiguracion(Configuracion config) {
        if (config.getCapacidadTotal() <= 0) {
            throw new IllegalArgumentException("La capacidad total debe ser mayor a cero.");
        }
        int suma = config.getCapacidadCarros() + config.getCapacidadMotos() + config.getCapacidadBicicletas();
        if (suma > config.getCapacidadTotal()) {
            throw new IllegalArgumentException(
                    "La suma de capacidades por tipo (" + suma + ") supera la capacidad total (" + config.getCapacidadTotal() + ").");
        }
        configuracionRepository.update(config);
    }
}
