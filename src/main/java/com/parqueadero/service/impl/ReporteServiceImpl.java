package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona la generación de reportes e historial
// SOLID-L: implementa IReporteService sin romper el contrato
// SOLID-D: depende de IRegistroRepository, no de la implementación concreta
import com.parqueadero.dto.ReporteDTO;
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.EstadoRegistro;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.IRegistroRepository;
import com.parqueadero.service.IReporteService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación de IReporteService.
 */
public class ReporteServiceImpl implements IReporteService {

    private final IRegistroRepository registroRepository;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public ReporteServiceImpl(IRegistroRepository registroRepository) {
        this.registroRepository = registroRepository;
    }

    @Override
    public List<Registro> getHistorial(String placa, LocalDate fecha, TipoVehiculo tipo) {
        List<Registro> todos;

        if (placa != null && !placa.isBlank()) {
            todos = registroRepository.findByPlaca(placa.toUpperCase().trim());
        } else if (fecha != null) {
            todos = registroRepository.findByFecha(fecha);
        } else {
            todos = registroRepository.findAll();
        }

        // Aplicar filtros adicionales en memoria
        return todos.stream()
                .filter(r -> tipo == null || r.getVehiculo().getTipo() == tipo)
                .filter(r -> fecha == null || placa != null ||
                        r.getHoraEntrada().toLocalDate().equals(fecha))
                .collect(Collectors.toList());
    }

    @Override
    public ReporteDTO getReporteDiario(LocalDate fecha) {
        List<Registro> registros = registroRepository.findByFecha(fecha);

        int totalIngresos   = registros.size();
        int totalSalidas    = (int) registros.stream()
                .filter(r -> r.getEstado() == EstadoRegistro.FINALIZADO).count();
        double recaudoTotal = registros.stream()
                .filter(r -> r.getEstado() == EstadoRegistro.FINALIZADO)
                .mapToDouble(r -> r.getValorPagado() != null ? r.getValorPagado() : 0)
                .sum();

        int ingresosCarros      = (int) registros.stream().filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.CARRO).count();
        int ingresosMotos       = (int) registros.stream().filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.MOTO).count();
        int ingresosBicicletas  = (int) registros.stream().filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.BICICLETA).count();

        double recaudoCarros = registros.stream()
                .filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.CARRO && r.getEstado() == EstadoRegistro.FINALIZADO)
                .mapToDouble(r -> r.getValorPagado() != null ? r.getValorPagado() : 0).sum();
        double recaudoMotos = registros.stream()
                .filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.MOTO && r.getEstado() == EstadoRegistro.FINALIZADO)
                .mapToDouble(r -> r.getValorPagado() != null ? r.getValorPagado() : 0).sum();
        double recaudoBicicletas = registros.stream()
                .filter(r -> r.getVehiculo().getTipo() == TipoVehiculo.BICICLETA && r.getEstado() == EstadoRegistro.FINALIZADO)
                .mapToDouble(r -> r.getValorPagado() != null ? r.getValorPagado() : 0).sum();

        return ReporteDTO.builder()
                .fecha(fecha)
                .totalIngresos(totalIngresos)
                .totalSalidas(totalSalidas)
                .recaudoTotal(recaudoTotal)
                .ocupacionPromedio(totalIngresos)
                .ingresosCarros(ingresosCarros)
                .ingresosMotos(ingresosMotos)
                .ingresosBicicletas(ingresosBicicletas)
                .recaudoCarros(recaudoCarros)
                .recaudoMotos(recaudoMotos)
                .recaudoBicicletas(recaudoBicicletas)
                .build();
    }
}
