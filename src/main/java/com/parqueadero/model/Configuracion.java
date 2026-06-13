package com.parqueadero.model;

// SOLID-S: esta clase solo representa la configuración de capacidad del parqueadero
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad con la configuración global de capacidades del parqueadero.
 * Solo existe un registro (id=1).
 */
@Entity
@Table(name = "configuracion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Configuracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "capacidad_total", nullable = false)
    private int capacidadTotal;

    @Column(name = "capacidad_carros", nullable = false)
    private int capacidadCarros;

    @Column(name = "capacidad_motos", nullable = false)
    private int capacidadMotos;

    @Column(name = "capacidad_bicicletas", nullable = false)
    private int capacidadBicicletas;
}
