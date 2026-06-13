package com.parqueadero.config;

// SOLID-S: esta clase solo gestiona el ciclo de vida del SessionFactory de Hibernate
// SOLID-D: el resto del sistema depende de esta clase a través del método estático,
//          no de una implementación de base de datos concreta
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Utilidad singleton para gestionar el SessionFactory de Hibernate.
 * Inicializa la configuración desde hibernate.cfg.xml al cargar la clase.
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY;

    static {
        try {
            SESSION_FACTORY = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(
                    "Error al inicializar Hibernate: " + e.getMessage());
        }
    }

    private HibernateUtil() {}

    /** Retorna el SessionFactory compartido de la aplicación. */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    /** Cierra el SessionFactory al terminar la aplicación. */
    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
