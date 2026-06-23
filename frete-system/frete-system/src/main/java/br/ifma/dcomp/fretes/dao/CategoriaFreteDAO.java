package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.CategoriaFrete;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * DAO específico para a entidade CategoriaFrete.
 */
public class CategoriaFreteDAO extends GenericDAOImpl<CategoriaFrete, Long> {

    public CategoriaFreteDAO(EntityManager em) {
        super(em, CategoriaFrete.class);
    }

    /**
     * Busca categorias pelo nome.
     */
    public List<CategoriaFrete> buscarPorNome(String nome) {
        String jpql = "SELECT c FROM CategoriaFrete c WHERE LOWER(c.nome) LIKE LOWER(:nome) ORDER BY c.nome";
        TypedQuery<CategoriaFrete> query = em.createQuery(jpql, CategoriaFrete.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
}
