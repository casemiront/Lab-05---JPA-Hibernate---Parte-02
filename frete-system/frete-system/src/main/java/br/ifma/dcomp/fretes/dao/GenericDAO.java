package br.ifma.dcomp.fretes.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interface genérica para o padrão DAO.
 * Define as operações CRUD comuns a todas as entidades.
 *
 * @param <T>  Tipo da entidade
 * @param <ID> Tipo da chave primária
 */
public interface GenericDAO<T, ID> {

    /**
     * Persiste uma nova entidade no banco de dados.
     */
    T salvar(T entidade);

    /**
     * Atualiza uma entidade existente.
     */
    T atualizar(T entidade);

    /**
     * Salva ou atualiza (merge) a entidade.
     */
    T salvarOuAtualizar(T entidade);

    /**
     * Remove uma entidade pelo objeto.
     */
    void remover(T entidade);

    /**
     * Remove uma entidade pelo ID.
     */
    void removerPorId(ID id);

    /**
     * Busca uma entidade pelo ID.
     */
    Optional<T> buscarPorId(ID id);

    /**
     * Retorna todas as entidades do tipo.
     */
    List<T> listarTodos();

    /**
     * Verifica se existe uma entidade com o ID informado.
     */
    boolean existe(ID id);

    /**
     * Retorna o total de registros.
     */
    long contar();
}
