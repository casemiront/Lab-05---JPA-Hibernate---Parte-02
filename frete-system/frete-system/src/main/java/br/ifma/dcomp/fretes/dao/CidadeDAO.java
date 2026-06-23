package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Cidade;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * DAO específico para a entidade Cidade.
 */
public class CidadeDAO extends GenericDAOImpl<Cidade, Long> {

    public CidadeDAO(EntityManager em) {
        super(em, Cidade.class);
    }

    /**
     * Lista cidades por UF.
     */
    public List<Cidade> listarPorUF(String uf) {
        String jpql = "SELECT c FROM Cidade c WHERE c.uf = :uf ORDER BY c.nome";
        TypedQuery<Cidade> query = em.createQuery(jpql, Cidade.class);
        query.setParameter("uf", uf.toUpperCase());
        return query.getResultList();
    }

    /**
     * Busca cidades pelo nome.
     */
    public List<Cidade> buscarPorNome(String nome) {
        String jpql = "SELECT c FROM Cidade c WHERE LOWER(c.nome) LIKE LOWER(:nome) ORDER BY c.nome";
        TypedQuery<Cidade> query = em.createQuery(jpql, Cidade.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
}
