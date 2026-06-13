package com.parqueadero.model;

// SOLID-S: esta clase solo representa el modelo de datos de un registro de ingreso/salida
import com.parqueadero.model.enums.EstadoRegistro;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que registra el ciclo de vida completo de un vehículo en el parqueadero.
 * Contiene: ingreso, salida, pago, espacio asignado y trazabilidad de usuarios.
 */
@Entity
@Table(name = "registros")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "espacio_id")
    private Espacio espacio;

    @Column(name = "hora_entrada", nullable = false)
    private LocalDateTime horaEntrada;

    @Column(name = "hora_salida")
    private LocalDateTime horaSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 12)
    @Builder.Default
    private EstadoRegistro estado = EstadoRegistro.ACTIVO;

    @Column(name = "valor_pagado")
    private Double valorPagado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_registro_id", nullable = false)
    private Usuario usuarioRegistro;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_salida_id")
    private Usuario usuarioSalida;

    @Column(name = "observacion", columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "motivo_anulacion", columnDefinition = "TEXT")
    private String motivoAnulacion;

    @Column(name = "pagado", nullable = false)
    @Builder.Default
    private boolean pagado = false;

    @PrePersist
    private void prePersist() {
        if (horaEntrada == null) {
            horaEntrada = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoRegistro.ACTIVO;
        }
    }
}
