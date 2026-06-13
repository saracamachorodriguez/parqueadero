package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Tarifa
// SOLID-L: implementa ITarifaRepository sin romper el contrato
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Tarifa;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.ITarifaRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate de ITarifaRepository.
 */
public class TarifaRepositoryImpl implements ITarifaRepository {

    @Override
    public Optional<Tarifa> findActivaByTipo(TipoVehiculo tipo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Tarifa tarifa = session.createQuery(
                    "FROM Tarifa t WHERE t.tipoVehiculo = :tipo AND t.activa = true ORDER BY t.id DESC", Tarifa.class)
                    .setParameter("tipo", tipo)
                    .setMaxResults(1)
                    .uniqueResultOptional()
                    .orElse(null);
            return Optional.ofNullable(tarifa);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar tarifa activa: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tarifa> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Tarifa ORDER BY tipoVehiculo", Tarifa.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tarifas: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Tarifa tarifa) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(tarifa);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al guardar tarifa: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Tarifa tarifa) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(tarifa);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al actualizar tarifa: " + e.getMessage(), e);
        }
    }
}
