package com.parqueadero.repository;

// SOLID-I: interfaz segregada solo para operaciones de Usuario
// SOLID-D: los servicios dependen de esta abstracción, no de la implementación concreta
import com.parqueadero.model.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad Usuario.
 */
public interface IUsuarioRepository {

    /** Busca un usuario por su nombre de usuario único. */
    Optional<Usuario> findByNombre(String nombre);

    /** Retorna todos los usuarios registrados. */
    List<Usuario> findAll();

    /** Persiste un nuevo usuario en la base de datos. */
    void save(Usuario usuario);

    /** Actualiza los datos de un usuario existente. */
    void update(Usuario usuario);

    /** Busca un usuario por su identificador primario. */
    Optional<Usuario> findById(Long id);
}
