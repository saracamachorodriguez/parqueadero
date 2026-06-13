package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones de autenticación
// SOLID-D: los controladores dependen de esta abstracción, no de la implementación
import com.parqueadero.model.Usuario;

import java.util.Optional;

/**
 * Contrato de lógica de negocio para autenticación y sesión de usuario.
 */
public interface IAuthService {

    /**
     * Verifica las credenciales y retorna el usuario si son válidas.
     * @param nombre nombre de usuario
     * @param contrasena contraseña en texto plano (se compara contra hash BCrypt)
     */
    Optional<Usuario> login(String nombre, String contrasena);

    /** Cierra la sesión del usuario actual. */
    void logout();

    /** Retorna el usuario autenticado actualmente en la sesión. */
    Usuario getUsuarioActual();
}
