package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Frete;
import br.ifma.dcomp.fretes.model.enums.StatusFrete;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * DAO específico para a entidade Frete.
 */
public class FreteDAO extends GenericDAOImpl<Frete, Long> {

    public FreteDAO(EntityManager em) {
        super(em, Frete.class);
    }

    /**
     * Busca frete pelo código único.
     */
    public Optional<Frete> buscarPorCodigo(int codigo) {
        String jpql = "SELECT f FROM Frete f " +
                      "LEFT JOIN FETCH f.cliente " +
                      "LEFT JOIN FETCH f.veiculo v " +
                      "LEFT JOIN FETCH v.filial " +
                      "LEFT JOIN FETCH f.cidadeOrigem " +
                      "LEFT JOIN FETCH f.cidadeDestino " +
                      "LEFT JOIN FETCH f.categoriaFrete " +
                      "WHERE f.codigo = :codigo";
        TypedQuery<Frete> query = em.createQuery(jpql, Frete.class);
        query.setParameter("codigo", codigo);
        return query.getResultStream().findFirst();
    }

    /**
     * Lista fretes por status.
     */
    public List<Frete> listarPorStatus(StatusFrete status) {
        String jpql = "SELECT f FROM Frete f " +
                      "JOIN FETCH f.cliente " +
                      "LEFT JOIN FETCH f.veiculo " +
                      "WHERE f.statusFrete = :status " +
                      "ORDER BY f.id";
        TypedQuery<Frete> query = em.createQuery(jpql, Frete.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

    /**
     * Lista fretes de um cliente específico.
     */
    public List<Frete> listarPorCliente(Long clienteId) {
        String jpql = "SELECT f FROM Frete f " +
                      "JOIN FETCH f.cliente c " +
                      "LEFT JOIN FETCH f.veiculo " +
                      "LEFT JOIN FETCH f.categoriaFrete " +
                      "WHERE c.id = :clienteId " +
                      "ORDER BY f.id DESC";
        TypedQuery<Frete> query = em.createQuery(jpql, Frete.class);
        query.setParameter("clienteId", clienteId);
        return query.getResultList();
    }

    /**
     * Busca um frete com todos os seus itens carregados.
     */
    public Optional<Frete> buscarComItens(Long freteId) {
        String jpql = "SELECT f FROM Frete f " +
                      "LEFT JOIN FETCH f.itens " +
                      "WHERE f.id = :id";
        TypedQuery<Frete> query = em.createQuery(jpql, Frete.class);
        query.setParameter("id", freteId);
        return query.getResultStream().findFirst();
    }

    /**
     * Gera o próximo código de frete disponível.
     */
    public int proximoCodigo() {
        String jpql = "SELECT COALESCE(MAX(f.codigo), 0) + 1 FROM Frete f";
        return em.createQuery(jpql, Integer.class).getSingleResult();
    }
}
