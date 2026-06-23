package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Distancia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Optional;

/**
 * DAO específico para a entidade Distancia.
 */
public class DistanciaDAO extends GenericDAOImpl<Distancia, Long> {

    public DistanciaDAO(EntityManager em) {
        super(em, Distancia.class);
    }

    /**
     * Busca a distância entre duas cidades (por origem e destino).
     */
    public Optional<Distancia> buscarPorOrigemDestino(Long origemId, Long destinoId) {
        String jpql = "SELECT d FROM Distancia d " +
                      "JOIN FETCH d.origem JOIN FETCH d.destino " +
                      "WHERE d.origem.id = :origemId AND d.destino.id = :destinoId";
        TypedQuery<Distancia> query = em.createQuery(jpql, Distancia.class);
        query.setParameter("origemId", origemId);
        query.setParameter("destinoId", destinoId);
        return query.getResultStream().findFirst();
    }
}
