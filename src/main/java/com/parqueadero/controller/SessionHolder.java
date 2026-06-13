package com.parqueadero.controller;

// SOLID-S: esta clase solo mantiene el estado de sesión del usuario actual en la aplicación
import com.parqueadero.model.Usuario;

/**
 * Contenedor estático de la sesión del usuario autenticado.
 * Permite acceder al usuario actual desde cualquier controlador.
 */
public final class SessionHolder {

    private static Usuario usuarioActual;

    private SessionHolder() {}

    /** Retorna el usuario actualmente autenticado. */
    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    /** Establece el usuario de la sesión actual. */
    public static void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    /** Limpia la sesión (logout). */
    public static void limpiar() {
        usuarioActual = null;
    }
}
