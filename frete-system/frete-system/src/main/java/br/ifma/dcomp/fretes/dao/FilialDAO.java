package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Filial;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * DAO específico para a entidade Filial.
 */
public class FilialDAO extends GenericDAOImpl<Filial, Long> {

    public FilialDAO(EntityManager em) {
        super(em, Filial.class);
    }

    /**
     * Lista filiais com seus veículos carregados (fetch join).
     */
    public List<Filial> listarComVeiculos() {
        String jpql = "SELECT DISTINCT f FROM Filial f LEFT JOIN FETCH f.veiculos v LEFT JOIN FETCH v.tipoVeiculo ORDER BY f.nome";
        return em.createQuery(jpql, Filial.class).getResultList();
    }

    /**
     * Busca filiais pelo nome.
     */
    public List<Filial> buscarPorNome(String nome) {
        String jpql = "SELECT f FROM Filial f WHERE LOWER(f.nome) LIKE LOWER(:nome) ORDER BY f.nome";
        TypedQuery<Filial> query = em.createQuery(jpql, Filial.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
}
