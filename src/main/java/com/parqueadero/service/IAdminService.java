package com.parqueadero.service;

// SOLID-I: interfaz segregada solo para operaciones administrativas
// SOLID-D: los controladores dependen de esta abstracción
import com.parqueadero.model.Configuracion;
import com.parqueadero.model.Usuario;

import java.util.List;

/**
 * Contrato de lógica de negocio para administración de usuarios, configuración y anulaciones.
 */
public interface IAdminService {

    /** Crea un nuevo usuario validando unicidad del nombre y hasheando la contraseña. */
    void crearUsuario(Usuario usuario);

    /** Actualiza datos de un usuario existente. */
    void actualizarUsuario(Usuario usuario);

    /** Retorna todos los usuarios del sistema. */
    List<Usuario> getUsuarios();

    /** Actualiza la configuración de capacidades del parqueadero. */
    void actualizarCapacidad(Configuracion config);

    /** Retorna la configuración global actual. */
    Configuracion getConfiguracion();

    /**
     * Anula un registro activo o finalizado con un motivo obligatorio.
     * Solo accesible por ADMIN.
     */
    void anularRegistro(Long registroId, String motivo, Long adminId);
}
