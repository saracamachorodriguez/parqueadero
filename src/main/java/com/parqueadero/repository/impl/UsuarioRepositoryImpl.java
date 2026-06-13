package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Usuario
// SOLID-L: implementa IUsuarioRepository y puede reemplazarla sin romper el sistema
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Usuario;
import com.parqueadero.repository.IUsuarioRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate de IUsuarioRepository.
 */
public class UsuarioRepositoryImpl implements IUsuarioRepository {

    @Override
    public Optional<Usuario> findByNombre(String nombre) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Usuario usuario = session.createQuery(
                    "FROM Usuario u WHERE u.nombre = :nombre", Usuario.class)
                    .setParameter("nombre", nombre)
                    .uniqueResult();
            return Optional.ofNullable(usuario);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar usuario por nombre: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Usuario ORDER BY nombre", Usuario.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener usuarios: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Usuario usuario) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(usuario);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al guardar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Usuario usuario) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(usuario);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al actualizar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(Usuario.class, id));
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar usuario por ID: " + e.getMessage(), e);
        }
    }
}
