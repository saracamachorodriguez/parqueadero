package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Espacio
// SOLID-L: implementa IEspacioRepository sin romper el contrato definido
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Espacio;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.IEspacioRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Implementación Hibernate de IEspacioRepository.
 */
public class EspacioRepositoryImpl implements IEspacioRepository {

    @Override
    public List<Espacio> findDisponiblesByTipo(TipoVehiculo tipo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Espacio e WHERE e.tipo = :tipo AND e.disponible = true ORDER BY e.nombre",
                    Espacio.class)
                    .setParameter("tipo", tipo)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar espacios disponibles: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Espacio> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Espacio ORDER BY tipo, nombre", Espacio.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener espacios: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Espacio espacio) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(espacio);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al actualizar espacio: " + e.getMessage(), e);
        }
    }
}
