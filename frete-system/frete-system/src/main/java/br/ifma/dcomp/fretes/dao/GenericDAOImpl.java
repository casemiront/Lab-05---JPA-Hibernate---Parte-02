package br.ifma.dcomp.fretes.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Implementação genérica do padrão DAO usando JPA/Hibernate.
 * Todas as DAOs específicas herdam desta classe.
 *
 * @param <T>  Tipo da entidade
 * @param <ID> Tipo da chave primária
 */
public abstract class GenericDAOImpl<T, ID> implements GenericDAO<T, ID> {

    protected final EntityManager em;
    private final Class<T> classeEntidade;

    protected GenericDAOImpl(EntityManager em, Class<T> classeEntidade) {
        this.em = em;
        this.classeEntidade = classeEntidade;
    }

    @Override
    public T salvar(T entidade) {
        em.persist(entidade);
        return entidade;
    }

    @Override
    public T atualizar(T entidade) {
        return em.merge(entidade);
    }

    @Override
    public T salvarOuAtualizar(T entidade) {
        return em.merge(entidade);
    }

    @Override
    public void remover(T entidade) {
        T managed = em.contains(entidade) ? entidade : em.merge(entidade);
        em.remove(managed);
    }

    @Override
    public void removerPorId(ID id) {
        Optional<T> entidade = buscarPorId(id);
        entidade.ifPresent(this::remover);
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        return Optional.ofNullable(em.find(classeEntidade, id));
    }

    @Override
    public List<T> listarTodos() {
        String jpql = "SELECT e FROM " + classeEntidade.getSimpleName() + " e";
        TypedQuery<T> query = em.createQuery(jpql, classeEntidade);
        return query.getResultList();
    }

    @Override
    public boolean existe(ID id) {
        return buscarPorId(id).isPresent();
    }

    @Override
    public long contar() {
        String jpql = "SELECT COUNT(e) FROM " + classeEntidade.getSimpleName() + " e";
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

    /**
     * Retorna o EntityManager para uso em subclasses.
     */
    protected EntityManager getEntityManager() {
        return em;
    }
}
