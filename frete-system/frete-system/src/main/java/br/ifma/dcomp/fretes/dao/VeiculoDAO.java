package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.Veiculo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * DAO específico para a entidade Veiculo.
 */
public class VeiculoDAO extends GenericDAOImpl<Veiculo, Long> {

    public VeiculoDAO(EntityManager em) {
        super(em, Veiculo.class);
    }

    /**
     * Busca veículo pela placa.
     */
    public Optional<Veiculo> buscarPorPlaca(String placa) {
        String jpql = "SELECT v FROM Veiculo v JOIN FETCH v.filial JOIN FETCH v.tipoVeiculo WHERE v.numeroPlaca = :placa";
        TypedQuery<Veiculo> query = em.createQuery(jpql, Veiculo.class);
        query.setParameter("placa", placa);
        return query.getResultStream().findFirst();
    }

    /**
     * Lista veículos de uma determinada filial.
     */
    public List<Veiculo> listarPorFilial(Long filialId) {
        String jpql = "SELECT v FROM Veiculo v JOIN FETCH v.tipoVeiculo WHERE v.filial.id = :filialId ORDER BY v.pesoMaximo";
        TypedQuery<Veiculo> query = em.createQuery(jpql, Veiculo.class);
        query.setParameter("filialId", filialId);
        return query.getResultList();
    }

    /**
     * Lista veículos com capacidade de peso maior ou igual ao informado,
     * ordenados do menor para o maior (para escolher o mais adequado).
     */
    public List<Veiculo> listarVeiculosComCapacidade(float pesoMinimo) {
        String jpql = "SELECT v FROM Veiculo v JOIN FETCH v.filial JOIN FETCH v.tipoVeiculo " +
                      "WHERE v.pesoMaximo >= :pesoMinimo ORDER BY v.pesoMaximo ASC";
        TypedQuery<Veiculo> query = em.createQuery(jpql, Veiculo.class);
        query.setParameter("pesoMinimo", (int) Math.ceil(pesoMinimo));
        return query.getResultList();
    }

    /**
     * Sugere o veículo mais adequado (menor capacidade suficiente) para o peso total.
     */
    public Optional<Veiculo> sugerirVeiculo(float pesoTotal) {
        List<Veiculo> veiculos = listarVeiculosComCapacidade(pesoTotal);
        return veiculos.isEmpty() ? Optional.empty() : Optional.of(veiculos.get(0));
    }
}
