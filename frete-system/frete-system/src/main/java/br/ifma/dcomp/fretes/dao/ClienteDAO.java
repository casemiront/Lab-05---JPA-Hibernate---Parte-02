package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * DAO específico para a entidade Cliente.
 */
public class ClienteDAO extends GenericDAOImpl<Cliente, Long> {

    public ClienteDAO(EntityManager em) {
        super(em, Cliente.class);
    }

    /**
     * Busca um cliente pelo CPF.
     */
    public Optional<Cliente> buscarPorCpf(String cpf) {
        String jpql = "SELECT c FROM Cliente c WHERE c.cpf = :cpf";
        TypedQuery<Cliente> query = em.createQuery(jpql, Cliente.class);
        query.setParameter("cpf", cpf);
        return query.getResultStream().findFirst();
    }

    /**
     * Lista apenas clientes ativos.
     */
    public List<Cliente> listarAtivos() {
        String jpql = "SELECT c FROM Cliente c WHERE c.ativo = true ORDER BY c.nome";
        return em.createQuery(jpql, Cliente.class).getResultList();
    }

    /**
     * Busca clientes pelo nome (busca parcial, case-insensitive).
     */
    public List<Cliente> buscarPorNome(String nome) {
        String jpql = "SELECT c FROM Cliente c WHERE LOWER(c.nome) LIKE LOWER(:nome) ORDER BY c.nome";
        TypedQuery<Cliente> query = em.createQuery(jpql, Cliente.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
}
