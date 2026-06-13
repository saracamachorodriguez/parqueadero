package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona el ciclo de ingreso y salida de vehículos
// SOLID-L: implementa IVehiculoService sin romper el contrato
// SOLID-D: depende de interfaces, nunca de implementaciones concretas
import com.parqueadero.model.Espacio;
import com.parqueadero.model.Registro;
import com.parqueadero.model.Usuario;
import com.parqueadero.model.Vehiculo;
import com.parqueadero.model.enums.EstadoRegistro;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.IEspacioRepository;
import com.parqueadero.repository.IRegistroRepository;
import com.parqueadero.repository.IUsuarioRepository;
import com.parqueadero.repository.IVehiculoRepository;
import com.parqueadero.service.IConfiguracionService;
import com.parqueadero.service.ITarifaService;
import com.parqueadero.service.IVehiculoService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de IVehiculoService.
 * Coordina el ingreso y salida usando repositorios y servicios auxiliares.
 */
public class VehiculoServiceImpl implements IVehiculoService {

    private final IVehiculoRepository vehiculoRepository;
    private final IRegistroRepository registroRepository;
    private final IEspacioRepository espacioRepository;
    private final IUsuarioRepository usuarioRepository;
    private final ITarifaService tarifaService;
    private final IConfiguracionService configuracionService;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public VehiculoServiceImpl(IVehiculoRepository vehiculoRepository,
                               IRegistroRepository registroRepository,
                               IEspacioRepository espacioRepository,
                               IUsuarioRepository usuarioRepository,
                               ITarifaService tarifaService,
                               IConfiguracionService configuracionService) {
        this.vehiculoRepository = vehiculoRepository;
        this.registroRepository = registroRepository;
        this.espacioRepository  = espacioRepository;
        this.usuarioRepository  = usuarioRepository;
        this.tarifaService      = tarifaService;
        this.configuracionService = configuracionService;
    }

    @Override
    public void registrarIngreso(String placa, TipoVehiculo tipo, Long espacioId, Long usuarioId) {
        final String placaNorm = placa.toUpperCase().trim();

        // Validar que no haya un ingreso activo para esta placa
        if (registroRepository.findActivoByPlaca(placaNorm).isPresent()) {
            throw new IllegalStateException("El vehículo con placa " + placaNorm + " ya tiene un ingreso activo.");
        }

        // Verificar capacidad disponible
        if (!hayCapacidadDisponible(tipo)) {
            throw new IllegalStateException("No hay capacidad disponible para: " + tipo);
        }

        // Obtener o crear vehículo
        Vehiculo vehiculo = vehiculoRepository.findByPlaca(placaNorm)
                .orElseGet(() -> {
                    Vehiculo v = Vehiculo.builder().placa(placaNorm).tipo(tipo).build();
                    vehiculoRepository.save(v);
                    return vehiculoRepository.findByPlaca(placaNorm)
                            .orElseThrow(() -> new RuntimeException("Error al guardar vehículo."));
                });

        // Obtener espacio (puede ser null si no se asigna uno)
        Espacio espacio = null;
        if (espacioId != null) {
            espacio = espacioRepository.findAll().stream()
                    .filter(e -> e.getId().equals(espacioId))
                    .findFirst()
                    .orElse(null);
            if (espacio != null) {
                espacio.setDisponible(false);
                espacioRepository.update(espacio);
            }
        }

        // Obtener usuario cajero
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        // Crear registro
        Registro registro = Registro.builder()
                .vehiculo(vehiculo)
                .espacio(espacio)
                .horaEntrada(LocalDateTime.now())
                .estado(EstadoRegistro.ACTIVO)
                .usuarioRegistro(usuario)
                .pagado(false)
                .build();

        registroRepository.save(registro);
    }

    @Override
    public void registrarSalida(Long registroId, Long usuarioId) {
        Registro registro = registroRepository.findAll().stream()
                .filter(r -> r.getId().equals(registroId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Registro no encontrado: " + registroId));

        if (registro.getEstado() != EstadoRegistro.ACTIVO) {
            throw new IllegalStateException("El registro no está activo.");
        }

        LocalDateTime horaSalida = LocalDateTime.now();
        double valor = tarifaService.calcularValor(
                registro.getVehiculo().getTipo(),
                registro.getHoraEntrada(),
                horaSalida);

        Usuario usuarioSalida = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        registro.setHoraSalida(horaSalida);
        registro.setValorPagado(valor);
        registro.setEstado(EstadoRegistro.FINALIZADO);
        registro.setPagado(true);
        registro.setUsuarioSalida(usuarioSalida);

        // Liberar espacio
        if (registro.getEspacio() != null) {
            Espacio espacio = registro.getEspacio();
            espacio.setDisponible(true);
            espacioRepository.update(espacio);
        }

        registroRepository.update(registro);
    }

    @Override
    public List<Registro> getVehiculosActivos() {
        return registroRepository.findActivos();
    }

    @Override
    public Optional<Registro> buscarPorPlaca(String placa) {
        return registroRepository.findActivoByPlaca(placa);
    }

    @Override
    public boolean hayCapacidadDisponible(TipoVehiculo tipo) {
        int capacidadMax;
        var config = configuracionService.getConfiguracion();
        capacidadMax = switch (tipo) {
            case CARRO     -> config.getCapacidadCarros();
            case MOTO      -> config.getCapacidadMotos();
            case BICICLETA -> config.getCapacidadBicicletas();
        };
        int activos = registroRepository.countActivosByTipo(tipo);
        return activos < capacidadMax;
    }
}
