package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de reportes e historial
// SOLID-D: los controladores dependen de esta abstracción
import com.parqueadero.dto.ReporteDTO;
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.TipoVehiculo;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de lógica de negocio para generación de reportes e historial.
 */
public interface IReporteService {

    /**
     * Retorna el historial filtrado por placa, fecha y/o tipo de vehículo.
     * Los parámetros nulos o vacíos se ignoran como filtro.
     */
    List<Registro> getHistorial(String placa, LocalDate fecha, TipoVehiculo tipo);

    /**
     * Genera el reporte estadístico consolidado de un día específico.
     */
    ReporteDTO getReporteDiario(LocalDate fecha);
}
