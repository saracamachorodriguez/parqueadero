package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Vehiculo
// SOLID-L: implementa IVehiculoRepository y puede reemplazarla sin romper el sistema
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Vehiculo;
import com.parqueadero.repository.IVehiculoRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Optional;

/**
 * Implementación Hibernate de IVehiculoRepository.
 */
public class VehiculoRepositoryImpl implements IVehiculoRepository {

    @Override
    public Optional<Vehiculo> findByPlaca(String placa) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Vehiculo vehiculo = session.createQuery(
                    "FROM Vehiculo v WHERE v.placa = :placa", Vehiculo.class)
                    .setParameter("placa", placa.toUpperCase().trim())
                    .uniqueResult();
            return Optional.ofNullable(vehiculo);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar vehículo por placa: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Vehiculo vehiculo) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(vehiculo);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al guardar vehículo: " + e.getMessage(), e);
        }
    }
}
