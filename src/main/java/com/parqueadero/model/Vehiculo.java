package com.parqueadero.model;

// SOLID-S: esta clase solo representa el modelo de datos de un vehículo
import com.parqueadero.model.enums.TipoVehiculo;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa un vehículo registrado en el sistema.
 * La placa se almacena siempre en mayúsculas.
 */
@Entity
@Table(name = "vehiculos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "placa", unique = true, nullable = false, length = 10)
    private String placa;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 12)
    private TipoVehiculo tipo;

    @PrePersist
    @PreUpdate
    private void normalizarPlaca() {
        if (placa != null) {
            placa = placa.toUpperCase().trim();
        }
    }
}
