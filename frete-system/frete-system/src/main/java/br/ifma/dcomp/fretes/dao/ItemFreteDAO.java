package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.ItemFrete;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * DAO específico para a entidade ItemFrete.
 */
public class ItemFreteDAO extends GenericDAOImpl<ItemFrete, Long> {

    public ItemFreteDAO(EntityManager em) {
        super(em, ItemFrete.class);
    }

    /**
     * Lista itens de um frete específico.
     */
    public List<ItemFrete> listarPorFrete(Long freteId) {
        String jpql = "SELECT i FROM ItemFrete i WHERE i.frete.id = :freteId ORDER BY i.descricao";
        TypedQuery<ItemFrete> query = em.createQuery(jpql, ItemFrete.class);
        query.setParameter("freteId", freteId);
        return query.getResultList();
    }

    /**
     * Calcula o peso total dos itens de um frete.
     */
    public float calcularPesoTotal(Long freteId) {
        String jpql = "SELECT COALESCE(SUM(i.peso), 0.0) FROM ItemFrete i WHERE i.frete.id = :freteId";
        Double resultado = em.createQuery(jpql, Double.class)
                             .setParameter("freteId", freteId)
                             .getSingleResult();
        return resultado.floatValue();
    }
}
