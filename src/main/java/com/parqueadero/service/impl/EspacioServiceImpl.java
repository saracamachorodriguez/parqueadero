package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona la disponibilidad de espacios físicos
// SOLID-L: implementa IEspacioService sin romper el contrato
// SOLID-D: depende de IEspacioRepository, no de la implementación
import com.parqueadero.model.Espacio;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.IEspacioRepository;
import com.parqueadero.service.IEspacioService;

import java.util.List;

/**
 * Implementación de IEspacioService.
 */
public class EspacioServiceImpl implements IEspacioService {

    private final IEspacioRepository espacioRepository;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public EspacioServiceImpl(IEspacioRepository espacioRepository) {
        this.espacioRepository = espacioRepository;
    }

    @Override
    public List<Espacio> getEspaciosDisponibles(TipoVehiculo tipo) {
        return espacioRepository.findDisponiblesByTipo(tipo);
    }

    @Override
    public void liberarEspacio(Long espacioId) {
        List<Espacio> todos = espacioRepository.findAll();
        todos.stream()
             .filter(e -> e.getId().equals(espacioId))
             .findFirst()
             .ifPresent(e -> {
                 e.setDisponible(true);
                 espacioRepository.update(e);
             });
    }

    @Override
    public void ocuparEspacio(Long espacioId) {
        List<Espacio> todos = espacioRepository.findAll();
        todos.stream()
             .filter(e -> e.getId().equals(espacioId))
             .findFirst()
             .ifPresent(e -> {
                 e.setDisponible(false);
                 espacioRepository.update(e);
             });
    }
}
