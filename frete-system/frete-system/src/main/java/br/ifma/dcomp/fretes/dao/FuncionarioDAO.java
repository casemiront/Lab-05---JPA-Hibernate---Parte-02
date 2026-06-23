package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Funcionario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * DAO específico para a entidade Funcionario.
 */
public class FuncionarioDAO extends GenericDAOImpl<Funcionario, Long> {

    public FuncionarioDAO(EntityManager em) {
        super(em, Funcionario.class);
    }

    /**
     * Busca funcionário pela matrícula.
     */
    public Optional<Funcionario> buscarPorMatricula(int matricula) {
        String jpql = "SELECT f FROM Funcionario f WHERE f.matricula = :matricula";
        TypedQuery<Funcionario> query = em.createQuery(jpql, Funcionario.class);
        query.setParameter("matricula", matricula);
        return query.getResultStream().findFirst();
    }

    /**
     * Lista funcionários por cargo.
     */
    public List<Funcionario> listarPorCargo(String cargo) {
        String jpql = "SELECT f FROM Funcionario f WHERE LOWER(f.cargo) LIKE LOWER(:cargo) ORDER BY f.nome";
        TypedQuery<Funcionario> query = em.createQuery(jpql, Funcionario.class);
        query.setParameter("cargo", "%" + cargo + "%");
        return query.getResultList();
    }
}
