package com.parqueadero.service.impl;

// SOLID-S: esta clase solo gestiona la autenticación y sesión del usuario
// SOLID-L: implementa IAuthService y puede reemplazarla sin romper el sistema
// SOLID-D: depende de IUsuarioRepository, no de una implementación concreta
import com.parqueadero.model.Usuario;
import com.parqueadero.repository.IUsuarioRepository;
import com.parqueadero.service.IAuthService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Implementación de IAuthService. Gestiona login/logout con BCrypt.
 */
public class AuthServiceImpl implements IAuthService {

    private final IUsuarioRepository usuarioRepository;
    private Usuario usuarioActual;

    /** Inyección de dependencia por constructor (SOLID-D). */
    public AuthServiceImpl(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Optional<Usuario> login(String nombre, String contrasena) {
        if (nombre == null || nombre.isBlank() || contrasena == null || contrasena.isBlank()) {
            return Optional.empty();
        }
        Optional<Usuario> opt = usuarioRepository.findByNombre(nombre.trim());
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        Usuario usuario = opt.get();
        if (!usuario.isActivo()) {
            return Optional.empty();
        }
        if (!BCrypt.checkpw(contrasena, usuario.getContrasena())) {
            return Optional.empty();
        }
        this.usuarioActual = usuario;
        return Optional.of(usuario);
    }

    @Override
    public void logout() {
        this.usuarioActual = null;
    }

    @Override
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
}
