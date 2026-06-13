package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Configuracion
// SOLID-L: implementa IConfiguracionRepository sin romper el contrato
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Configuracion;
import com.parqueadero.repository.IConfiguracionRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Implementación Hibernate de IConfiguracionRepository.
 * Siempre opera sobre el primer registro (configuración global única).
 */
public class ConfiguracionRepositoryImpl implements IConfiguracionRepository {

    @Override
    public Configuracion get() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Configuracion config = session.createQuery(
                    "FROM Configuracion", Configuracion.class)
                    .setMaxResults(1)
                    .uniqueResult();
            if (config == null) {
                config = Configuracion.builder()
                        .capacidadTotal(50).capacidadCarros(30)
                        .capacidadMotos(15).capacidadBicicletas(5).build();
            }
            return config;
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener configuración: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Configuracion config) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(config);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al actualizar configuración: " + e.getMessage(), e);
        }
    }
}
