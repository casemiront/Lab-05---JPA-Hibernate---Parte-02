package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.TipoVeiculo;
import jakarta.persistence.EntityManager;

/**
 * DAO específico para a entidade TipoVeiculo.
 */
public class TipoVeiculoDAO extends GenericDAOImpl<TipoVeiculo, Long> {

    public TipoVeiculoDAO(EntityManager em) {
        super(em, TipoVeiculo.class);
    }
}
