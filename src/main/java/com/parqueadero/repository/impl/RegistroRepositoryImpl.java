package com.parqueadero.repository.impl;

// SOLID-S: esta clase solo gestiona el acceso a datos de Registro
// SOLID-L: implementa IRegistroRepository sin romper el contrato
import com.parqueadero.config.HibernateUtil;
import com.parqueadero.model.Registro;
import com.parqueadero.model.enums.EstadoRegistro;
import com.parqueadero.model.enums.TipoVehiculo;
import com.parqueadero.repository.IRegistroRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate de IRegistroRepository.
 */
public class RegistroRepositoryImpl implements IRegistroRepository {

    @Override
    public void save(Registro registro) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(registro);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al guardar registro: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Registro registro) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(registro);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error al actualizar registro: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Registro> findActivos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Registro r WHERE r.estado = :estado ORDER BY r.horaEntrada DESC",
                    Registro.class)
                    .setParameter("estado", EstadoRegistro.ACTIVO)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar registros activos: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Registro> findActivoByPlaca(String placa) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Registro reg = session.createQuery(
                    "FROM Registro r WHERE r.vehiculo.placa = :placa AND r.estado = :estado",
                    Registro.class)
                    .setParameter("placa", placa.toUpperCase().trim())
                    .setParameter("estado", EstadoRegistro.ACTIVO)
                    .uniqueResult();
            return Optional.ofNullable(reg);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar registro activo por placa: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Registro> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Registro ORDER BY horaEntrada DESC", Registro.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener todos los registros: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Registro> findByPlaca(String placa) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Registro r WHERE r.vehiculo.placa = :placa ORDER BY r.horaEntrada DESC",
                    Registro.class)
                    .setParameter("placa", placa.toUpperCase().trim())
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar registros por placa: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Registro> findByFecha(LocalDate fecha) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.atTime(23, 59, 59);
            return session.createQuery(
                    "FROM Registro r WHERE r.horaEntrada BETWEEN :inicio AND :fin ORDER BY r.horaEntrada DESC",
                    Registro.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar registros por fecha: " + e.getMessage(), e);
        }
    }

    @Override
    public int countActivos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "SELECT COUNT(r) FROM Registro r WHERE r.estado = :estado", Long.class)
                    .setParameter("estado", EstadoRegistro.ACTIVO)
                    .uniqueResult();
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            throw new RuntimeException("Error al contar registros activos: " + e.getMessage(), e);
        }
    }

    @Override
    public int countActivosByTipo(TipoVehiculo tipo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "SELECT COUNT(r) FROM Registro r WHERE r.estado = :estado AND r.vehiculo.tipo = :tipo",
                    Long.class)
                    .setParameter("estado", EstadoRegistro.ACTIVO)
                    .setParameter("tipo", tipo)
                    .uniqueResult();
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            throw new RuntimeException("Error al contar activos por tipo: " + e.getMessage(), e);
        }
    }
}
