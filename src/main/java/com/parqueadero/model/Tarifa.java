package com.parqueadero.model;

// SOLID-S: esta clase solo representa el modelo de datos de una tarifa de cobro
// SOLID-O: si se necesita un nuevo tipo de tarifa se extiende sin modificar esta clase
import com.parqueadero.model.enums.TipoVehiculo;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa la tarifa por hora para un tipo de vehículo.
 * Solo puede existir una tarifa activa por tipo de vehículo.
 */
@Entity
@Table(name = "tarifas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_vehiculo", nullable = false, length = 12)
    private TipoVehiculo tipoVehiculo;

    @Column(name = "valor_hora", nullable = false)
    private Double valorHora;

    @Column(name = "activa", nullable = false)
    @Builder.Default
    private boolean activa = true;

    @Column(name = "fecha_vigencia")
    private LocalDateTime fechaVigencia;

    @PrePersist
    private void prePersist() {
        if (fechaVigencia == null) {
            fechaVigencia = LocalDateTime.now();
        }
    }
}
