package br.ifma.dcomp.fretes.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utilitário para gerenciar o EntityManagerFactory do JPA.
 * Usa o padrão Singleton para garantir apenas uma instância do factory.
 */
public class JPAUtil {

    private static final String PERSISTENCE_UNIT_H2 = "frete-h2";
    private static final String PERSISTENCE_UNIT_MYSQL = "frete-mysql";

    private static EntityManagerFactory factory;

    private JPAUtil() {}

    /**
     * Inicializa o factory com H2 (padrão para testes).
     */
    public static EntityManagerFactory getFactory() {
        if (factory == null || !factory.isOpen()) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_H2);
        }
        return factory;
    }

    /**
     * Inicializa o factory com uma unidade de persistência específica.
     */
    public static EntityManagerFactory getFactory(String persistenceUnit) {
        if (factory == null || !factory.isOpen()) {
            factory = Persistence.createEntityManagerFactory(persistenceUnit);
        }
        return factory;
    }

    /**
     * Cria e retorna um novo EntityManager.
     */
    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    /**
     * Cria EntityManager para MySQL (produção).
     */
    public static EntityManager getEntityManagerMySQL() {
        return getFactory(PERSISTENCE_UNIT_MYSQL).createEntityManager();
    }

    /**
     * Fecha o factory ao encerrar a aplicação.
     */
    public static void fechar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
