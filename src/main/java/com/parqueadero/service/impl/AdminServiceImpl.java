package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona operaciones administrativas (usuarios, config, anulaciones)
// SOLID-L: implementa IAdminService sin romper el contrato
// SOLID-D: depende de interfaces, no de implementaciones concretas
import com.parqueadero.model.Configuracion;
import com.parqueadero.model.Registro;
import com.parqueadero.model.Usuario;
import com.parqueadero.model.enums.EstadoRegistro;
import com.parqueadero.repository.IConfiguracionRepository;
import com.parqueadero.repository.IRegistroRepository;
import com.parqueadero.repository.IUsuarioRepository;
import com.parqueadero.service.IAdminService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/**
 * Implementación de IAdminService.
 */
public class AdminServiceImpl implements IAdminService {

    private final IUsuarioRepository usuarioRepository;
    private final IConfiguracionRepository configuracionRepository;
    private final IRegistroRepository registroRepository;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public AdminServiceImpl(IUsuarioRepository usuarioRepository,
                            IConfiguracionRepository configuracionRepository,
                            IRegistroRepository registroRepository) {
        this.usuarioRepository        = usuarioRepository;
        this.configuracionRepository  = configuracionRepository;
        this.registroRepository       = registroRepository;
    }

    @Override
    public void crearUsuario(Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
        }
        if (usuarioRepository.findByNombre(usuario.getNombre()).isPresent()) {
            throw new IllegalStateException("Ya existe un usuario con el nombre: " + usuario.getNombre());
        }
        // Hashear contraseña con BCrypt
        String hash = BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt(10));
        usuario.setContrasena(hash);
        usuarioRepository.save(usuario);
    }

    @Override
    public void actualizarUsuario(Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
        }
        // Solo hashear si la contraseña cambió (no empieza con $2a$)
        if (!usuario.getContrasena().startsWith("$2a$")) {
            String hash = BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt(10));
            usuario.setContrasena(hash);
        }
        usuarioRepository.update(usuario);
    }

    @Override
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    public void actualizarCapacidad(Configuracion config) {
        if (config.getCapacidadTotal() <= 0) {
            throw new IllegalArgumentException("La capacidad total debe ser mayor a cero.");
        }
        configuracionRepository.update(config);
    }

    @Override
    public Configuracion getConfiguracion() {
        return configuracionRepository.get();
    }

    @Override
    public void anularRegistro(Long registroId, String motivo, Long adminId) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de anulación es obligatorio.");
        }
        Registro registro = registroRepository.findAll().stream()
                .filter(r -> r.getId().equals(registroId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Registro no encontrado: " + registroId));

        if (registro.getEstado() == EstadoRegistro.ANULADO) {
            throw new IllegalStateException("El registro ya está anulado.");
        }

        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin no encontrado: " + adminId));

        registro.setEstado(EstadoRegistro.ANULADO);
        registro.setMotivoAnulacion(motivo.trim());
        registro.setUsuarioSalida(admin);

        // Liberar espacio si estaba ocupado
        if (registro.getEspacio() != null && !registro.getEspacio().isDisponible()) {
            registro.getEspacio().setDisponible(true);
        }

        registroRepository.update(registro);
    }
}
