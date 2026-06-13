package com.parqueadero.dto;

// SOLID-S: esta clase solo transporta los datos agregados del reporte diario hacia la vista
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO con el resumen estadístico del reporte diario del parqueadero.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteDTO {
    private LocalDate fecha;
    private int totalIngresos;
    private int totalSalidas;
    private double recaudoTotal;
    private double ocupacionPromedio;
    private int ingresosCarros;
    private int ingresosMotos;
    private int ingresosBicicletas;
    private double recaudoCarros;
    private double recaudoMotos;
    private double recaudoBicicletas;
}
