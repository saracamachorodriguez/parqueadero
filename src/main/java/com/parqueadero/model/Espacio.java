package com.parqueadero.model;

// SOLID-S: esta clase solo representa el modelo de datos de un espacio físico del parqueadero
import com.parqueadero.model.enums.TipoVehiculo;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa un espacio físico disponible en el parqueadero.
 * Cada espacio acepta solo un tipo de vehículo.
 */
@Entity
@Table(name = "espacios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Espacio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 10)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 12)
    private TipoVehiculo tipo;

    @Column(name = "disponible", nullable = false)
    @Builder.Default
    private boolean disponible = true;
}
