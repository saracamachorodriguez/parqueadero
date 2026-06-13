package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona la lógica de cálculo y persistencia de tarifas
// SOLID-L: implementa ITarifaService sin romper el contrato
// SOLID-D: depende de ITarifaRepository, no de la implementación
import com.parqueadero.model.Tarifa;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.ITarifaRepository;
import com.parqueadero.service.ITarifaService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementación de ITarifaService. Calcula valor por hora con fracción cobrada.
 */
public class TarifaServiceImpl implements ITarifaService {

    private final ITarifaRepository tarifaRepository;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public TarifaServiceImpl(ITarifaRepository tarifaRepository) {
        this.tarifaRepository = tarifaRepository;
    }

    @Override
    public double calcularValor(TipoVehiculo tipo, LocalDateTime entrada, LocalDateTime salida) {
        Tarifa tarifa = tarifaRepository.findActivaByTipo(tipo)
                .orElseThrow(() -> new RuntimeException("No hay tarifa activa para: " + tipo));

        Duration duracion = Duration.between(entrada, salida);
        // Se cobra por hora completa o fracción (mínimo 1 hora)
        long minutos = duracion.toMinutes();
        if (minutos <= 0) minutos = 1;
        double horas = Math.ceil(minutos / 60.0);
        if (horas < 1) horas = 1;

        return horas * tarifa.getValorHora();
    }

    @Override
    public List<Tarifa> getTarifas() {
        return tarifaRepository.findAll();
    }

    @Override
    public void guardarTarifa(Tarifa tarifa) {
        if (tarifa.getValorHora() == null || tarifa.getValorHora() <= 0) {
            throw new IllegalArgumentException("El valor por hora debe ser mayor a cero.");
        }
        tarifaRepository.save(tarifa);
    }

    @Override
    public void actualizarTarifa(Tarifa tarifa) {
        if (tarifa.getValorHora() == null || tarifa.getValorHora() <= 0) {
            throw new IllegalArgumentException("El valor por hora debe ser mayor a cero.");
        }
        tarifaRepository.update(tarifa);
    }
}
