package br.ifma.dcomp.fretes.service;

import br.ifma.dcomp.fretes.dao.*;
import br.ifma.dcomp.fretes.exception.*;
import br.ifma.dcomp.fretes.model.*;
import br.ifma.dcomp.fretes.model.enums.StatusFrete;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de Cadastro e Gerenciamento de Fretes.
 *
 * Implementa as regras de negócio conforme especificação:
 *  - Tarefa 01: Registrar novo frete com validações
 *  - Tarefa 02: Calcular valor do frete
 *  - Atualização de status com restrições de transição
 *  - Sugestão automática de veículo
 *
 * Fórmula: ValorFrete = (D × VKM + AD) × (1 + P_peso) × (1 + P_categoria)
 */
public class FreteService {

    // Valor padrão do km rodado: R$ 2,00
    public static final BigDecimal VALOR_KM_RODADO_PADRAO = new BigDecimal("2.00");

    private final EntityManager em;
    private final FreteDAO freteDAO;
    private final ClienteDAO clienteDAO;
    private final VeiculoDAO veiculoDAO;
    private final DistanciaDAO distanciaDAO;
    private final CategoriaFreteDAO categoriaFreteDAO;

    public FreteService(EntityManager em) {
        this.em = em;
        this.freteDAO = new FreteDAO(em);
        this.clienteDAO = new ClienteDAO(em);
        this.veiculoDAO = new VeiculoDAO(em);
        this.distanciaDAO = new DistanciaDAO(em);
        this.categoriaFreteDAO = new CategoriaFreteDAO(em);
    }

    // =========================================================================
    // TAREFA 01 - Registrar novo frete
    // =========================================================================

    /**
     * Registra um novo frete no sistema com todas as validações de negócio.
     *
     * Validações:
     * - Cliente obrigatório e ativo
     * - Cidade origem diferente da cidade destino
     * - Distância cadastrada entre as cidades
     * - Pelo menos 1 item no frete
     * - Veículo válido (manual ou sugerido automaticamente)
     * - Status inicial: PENDENTE
     *
     * @param frete Frete a ser registrado (já com cliente, cidades, itens e categoria)
     * @return Frete persistido com código gerado e valor calculado
     * @throws FreteException se alguma validação falhar
     */
    public Frete registrarFrete(Frete frete) {
        // 1. Validar cliente
        validarCliente(frete.getCliente());

        // 2. Validar cidades (origem != destino)
        validarCidades(frete.getCidadeOrigem(), frete.getCidadeDestino());

        // 3. Verificar distância cadastrada
        Distancia distancia = buscarDistancia(frete.getCidadeOrigem(), frete.getCidadeDestino());

        // 4. Validar itens (pelo menos 1)
        validarItens(frete.getItens());

        // 5. Sugestão automática de veículo se não informado
        if (frete.getVeiculo() == null) {
            float pesoTotal = frete.calcularPesoTotal();
            Veiculo veiculoSugerido = sugerirVeiculo(pesoTotal);
            frete.setVeiculo(veiculoSugerido);
        } else {
            // Validar veículo informado
            validarVeiculo(frete.getVeiculo(), frete.calcularPesoTotal());
        }

        // 6. Status inicial PENDENTE
        frete.setStatusFrete(StatusFrete.PENDENTE);

        // 7. Valor KM padrão se não informado
        if (frete.getValorKmRodado() == null) {
            frete.setValorKmRodado(VALOR_KM_RODADO_PADRAO);
        }

        // 8. Calcular valor do frete
        BigDecimal valorCalculado = calcularValorFrete(frete, distancia);
        frete.setValorFrete(valorCalculado);

        // 9. Gerar código único
        frete.setCodigo(freteDAO.proximoCodigo());

        // 10. Persistir
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            freteDAO.salvar(frete);
            tx.commit();
            return frete;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new FreteException("Erro ao persistir o frete: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // TAREFA 02 - Calcular valor do frete
    // =========================================================================

    /**
     * Calcula o valor completo do frete usando a fórmula:
     *
     * ValorFrete = (D × VKM + AD) × (1 + P_peso) × (1 + P_categoria)
     *
     * Onde:
     * - D           = distância em km entre origem e destino
     * - VKM         = valor do km rodado (padrão R$ 2,00)
     * - AD          = adicional fixo da distância (adicionalKmRodado)
     * - P_peso      = percentual adicional por peso total dos itens
     *                 até 100kg: 0% | 100-300kg: 10% | >300kg: 20%
     * - P_categoria = percentualAdicional da CategoriaFrete
     *
     * @param frete Frete com itens, veículo, cidades e categoria preenchidos
     * @return Valor calculado do frete
     * @throws FreteException se os dados necessários para o cálculo forem inválidos
     */
    public BigDecimal calcularValorFrete(Frete frete) {
        // Validações para cálculo avulso
        validarCidades(frete.getCidadeOrigem(), frete.getCidadeDestino());
        Distancia distancia = buscarDistancia(frete.getCidadeOrigem(), frete.getCidadeDestino());
        validarVeiculo(frete.getVeiculo(), frete.calcularPesoTotal());
        return calcularValorFrete(frete, distancia);
    }

    /**
     * Método interno de cálculo, recebendo a distância já buscada.
     */
    private BigDecimal calcularValorFrete(Frete frete, Distancia distancia) {
        // D = distância em km
        BigDecimal distanciaKm = new BigDecimal(distancia.getQuilometros());

        // VKM = valor km rodado
        BigDecimal vkm = frete.getValorKmRodado() != null
                ? frete.getValorKmRodado()
                : VALOR_KM_RODADO_PADRAO;

        // AD = adicional fixo da distância
        BigDecimal adicionalDistancia = distancia.getAdicionalKmRodado() != null
                ? distancia.getAdicionalKmRodado()
                : BigDecimal.ZERO;

        // Base = D × VKM + AD
        BigDecimal base = distanciaKm.multiply(vkm).add(adicionalDistancia);

        // P_peso = percentual por peso total
        float pesoTotal = frete.calcularPesoTotal();
        BigDecimal percentualPeso = calcularPercentualPeso(pesoTotal);

        // P_categoria = percentual da categoria
        BigDecimal percentualCategoria = BigDecimal.ZERO;
        if (frete.getCategoriaFrete() != null) {
            percentualCategoria = BigDecimal.valueOf(frete.getCategoriaFrete().getPercentualAdicional());
        }

        // ValorFrete = base × (1 + P_peso) × (1 + P_categoria)
        BigDecimal fatorPeso = BigDecimal.ONE.add(percentualPeso);
        BigDecimal fatorCategoria = BigDecimal.ONE.add(percentualCategoria);

        BigDecimal valorFinal = base.multiply(fatorPeso).multiply(fatorCategoria);
        return valorFinal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Determina o percentual adicional baseado no peso total dos itens.
     * - Até 100kg   : 0%
     * - 100 a 300kg : 10%
     * - Acima 300kg : 20%
     */
    public BigDecimal calcularPercentualPeso(float pesoTotal) {
        if (pesoTotal <= 100f) {
            return BigDecimal.ZERO;
        } else if (pesoTotal <= 300f) {
            return new BigDecimal("0.10"); // 10%
        } else {
            return new BigDecimal("0.20"); // 20%
        }
    }

    // =========================================================================
    // ATUALIZAÇÃO DE STATUS COM RESTRIÇÕES
    // =========================================================================

    /**
     * Atualiza o status de um frete respeitando as regras de transição:
     * - Não permite retrocesso de status
     * - Não permite alteração de frete CANCELADO
     * - EM_TRANSPORTE exige veículo associado e status PENDENTE
     *
     * @param freteId   ID do frete a ser atualizado
     * @param novoStatus Novo status desejado
     * @return Frete atualizado
     * @throws StatusFreteException se a transição for inválida
     * @throws FreteException       se o frete não for encontrado
     */
    public Frete atualizarStatus(Long freteId, StatusFrete novoStatus) {
        Frete frete = freteDAO.buscarPorId(freteId)
                .orElseThrow(() -> new FreteException("Frete não encontrado com id: " + freteId));

        StatusFrete statusAtual = frete.getStatusFrete();

        // Verificar se a transição é permitida
        if (!statusAtual.podeTransicionarPara(novoStatus)) {
            throw new StatusFreteException(statusAtual, novoStatus);
        }

        // Regra extra: EM_TRANSPORTE exige veículo associado
        if (novoStatus == StatusFrete.EM_TRANSPORTE && frete.getVeiculo() == null) {
            throw new FreteException(
                "Não é possível colocar o frete EM_TRANSPORTE sem um veículo associado."
            );
        }

        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            frete.setStatusFrete(novoStatus);
            freteDAO.atualizar(frete);
            tx.commit();
            return frete;
        } catch (FreteException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new FreteException("Erro ao atualizar status do frete: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // SUGESTÃO AUTOMÁTICA DE VEÍCULO
    // =========================================================================

    /**
     * Seleciona automaticamente o veículo mais adequado (menor capacidade suficiente)
     * para o peso total informado.
     *
     * @param pesoTotal Peso total dos itens em kg
     * @return Veículo sugerido
     * @throws VeiculoInsuficienteException se nenhum veículo tiver capacidade suficiente
     */
    public Veiculo sugerirVeiculo(float pesoTotal) {
        return veiculoDAO.sugerirVeiculo(pesoTotal)
                .orElseThrow(() -> new VeiculoInsuficienteException(pesoTotal));
    }

    // =========================================================================
    // CONSULTAS
    // =========================================================================

    public Optional<Frete> buscarPorId(Long id) {
        return freteDAO.buscarPorId(id);
    }

    public Optional<Frete> buscarPorCodigo(int codigo) {
        return freteDAO.buscarPorCodigo(codigo);
    }

    public List<Frete> listarPorStatus(StatusFrete status) {
        return freteDAO.listarPorStatus(status);
    }

    public List<Frete> listarPorCliente(Long clienteId) {
        return freteDAO.listarPorCliente(clienteId);
    }

    public List<Frete> listarTodos() {
        return freteDAO.listarTodos();
    }

    // =========================================================================
    // VALIDAÇÕES PRIVADAS
    // =========================================================================

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new FreteException("Cliente é obrigatório para registrar um frete.");
        }
        if (cliente.getId() == null) {
            throw new FreteException("Cliente deve estar previamente cadastrado no sistema.");
        }
        // Recarrega para garantir dados atualizados
        Cliente clienteDB = clienteDAO.buscarPorId(cliente.getId())
                .orElseThrow(() -> new FreteException(
                    "Cliente não encontrado com id: " + cliente.getId()));
        if (!clienteDB.isAtivo()) {
            throw new FreteException("Não é possível registrar frete para cliente inativo: " + clienteDB.getNome());
        }
    }

    private void validarCidades(Cidade origem, Cidade destino) {
        if (origem == null || origem.getId() == null) {
            throw new FreteException("Cidade de origem é obrigatória.");
        }
        if (destino == null || destino.getId() == null) {
            throw new FreteException("Cidade de destino é obrigatória.");
        }
        if (origem.getId().equals(destino.getId())) {
            throw new FreteException(
                "Cidade de origem e de destino não podem ser a mesma cidade."
            );
        }
    }

    private Distancia buscarDistancia(Cidade origem, Cidade destino) {
        return distanciaDAO.buscarPorOrigemDestino(origem.getId(), destino.getId())
                .orElseThrow(() -> new FreteException(
                    String.format("Distância não cadastrada entre as cidades de origem (id=%d) e destino (id=%d).",
                        origem.getId(), destino.getId())
                ));
    }

    private void validarItens(List<ItemFrete> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new FreteException("O frete deve ter pelo menos 1 item para transporte.");
        }
        for (ItemFrete item : itens) {
            if (item.getDescricao() == null || item.getDescricao().isBlank()) {
                throw new FreteException("Todos os itens devem ter uma descrição.");
            }
            if (item.getPeso() <= 0) {
                throw new FreteException("O peso de cada item deve ser maior que zero. Item: " + item.getDescricao());
            }
        }
    }

    private void validarVeiculo(Veiculo veiculo, float pesoTotal) {
        if (veiculo == null) {
            throw new FreteException("Veículo é obrigatório.");
        }
        if (veiculo.getFilial() == null) {
            throw new FreteException("O veículo deve estar associado a uma filial.");
        }
        if (veiculo.getPesoMaximo() != null && pesoTotal > veiculo.getPesoMaximo()) {
            throw new FreteException(
                String.format("O peso total dos itens (%.2f kg) excede a capacidade do veículo (%d kg). Placa: %s",
                    pesoTotal, veiculo.getPesoMaximo(), veiculo.getNumeroPlaca())
            );
        }
    }
}
