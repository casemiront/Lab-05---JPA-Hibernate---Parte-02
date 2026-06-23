package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Dependente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * DAO específico para a entidade Dependente.
 */
public class DependenteDAO extends GenericDAOImpl<Dependente, Long> {

    public DependenteDAO(EntityManager em) {
        super(em, Dependente.class);
    }

    /**
     * Lista dependentes de uma PessoaFisica pelo ID.
     */
    public List<Dependente> listarPorPessoaFisica(Long pessoaFisicaId) {
        String jpql = "SELECT d FROM Dependente d WHERE d.pessoaFisica.id = :id ORDER BY d.nome";
        TypedQuery<Dependente> query = em.createQuery(jpql, Dependente.class);
        query.setParameter("id", pessoaFisicaId);
        return query.getResultList();
    }
}
