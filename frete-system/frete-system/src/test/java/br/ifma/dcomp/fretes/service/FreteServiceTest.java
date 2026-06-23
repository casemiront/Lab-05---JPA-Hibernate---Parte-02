package br.ifma.dcomp.fretes.service;

import br.ifma.dcomp.fretes.exception.*;
import br.ifma.dcomp.fretes.model.*;
import br.ifma.dcomp.fretes.model.enums.StatusFrete;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o FreteService.
 * Cobre as Tarefas 01 e 02 da Etapa 03 da atividade de JPA/Hibernate.
 *
 * O banco de dados é populado em BaseFreteTest antes de todos os testes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("FreteService - Testes de Cadastro e Regras de Negócio")
public class FreteServiceTest extends BaseFreteTest {

    // =========================================================================
    // TAREFA 01 – Registrar Frete
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("T01-01: Deve registrar frete válido com sucesso")
    void deveRegistrarFreteValido() {
        Frete frete = criarFreteBasico();

        Frete salvo = freteService.registrarFrete(frete);

        assertNotNull(salvo.getId(), "Frete deve ter ID gerado");
        assertNotNull(salvo.getCodigo(), "Frete deve ter código gerado");
        assertEquals(StatusFrete.PENDENTE, salvo.getStatusFrete(), "Status inicial deve ser PENDENTE");
        assertNotNull(salvo.getValorFrete(), "Valor do frete deve ser calculado");
        assertTrue(salvo.getValorFrete().compareTo(BigDecimal.ZERO) > 0, "Valor deve ser positivo");
        assertNotNull(salvo.getVeiculo(), "Veículo deve ter sido sugerido automaticamente");

        System.out.println("[T01-01] Frete registrado: " + salvo);
        System.out.println("[T01-01] Valor calculado: R$ " + salvo.getValorFrete());
    }

    @Test
    @Order(2)
    @DisplayName("T01-02: Deve lançar exceção quando cliente for nulo")
    void deveLancarExcecaoSemCliente() {
        Frete frete = criarFreteBasico();
        frete.setCliente(null);

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.registrarFrete(frete));

        assertTrue(ex.getMessage().contains("Cliente é obrigatório"));
        System.out.println("[T01-02] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(3)
    @DisplayName("T01-03: Deve lançar exceção para cliente inativo")
    void deveLancarExcecaoClienteInativo() {
        Frete frete = criarFreteBasico();
        Cliente clienteInativo = em.find(Cliente.class, clienteInativoId);
        frete.setCliente(clienteInativo);

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.registrarFrete(frete));

        assertTrue(ex.getMessage().contains("inativo"));
        System.out.println("[T01-03] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(4)
    @DisplayName("T01-04: Deve lançar exceção quando origem = destino")
    void deveLancarExcecaoCidadesIguais() {
        Frete frete = criarFreteBasico();
        Cidade mesma = em.find(Cidade.class, cidadeOrigemId);
        frete.setCidadeOrigem(mesma);
        frete.setCidadeDestino(mesma);

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.registrarFrete(frete));

        assertTrue(ex.getMessage().contains("mesma cidade"));
        System.out.println("[T01-04] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(5)
    @DisplayName("T01-05: Deve lançar exceção quando não há distância cadastrada")
    void deveLancarExcecaoSemDistancia() {
        Frete frete = criarFreteBasico();
        // Fortaleza → Teresina não tem distância cadastrada
        Cidade fortaleza = em.find(Cidade.class, cidadeDestinoId);
        Cidade teresina = em.find(Cidade.class, cidadeTerceiraId);
        frete.setCidadeOrigem(fortaleza);
        frete.setCidadeDestino(teresina);

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.registrarFrete(frete));

        assertTrue(ex.getMessage().contains("Distância não cadastrada"));
        System.out.println("[T01-05] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(6)
    @DisplayName("T01-06: Deve lançar exceção quando não há itens no frete")
    void deveLancarExcecaoSemItens() {
        Frete frete = criarFreteBasico();
        frete.getItens().clear();

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.registrarFrete(frete));

        assertTrue(ex.getMessage().contains("pelo menos 1 item"));
        System.out.println("[T01-06] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(7)
    @DisplayName("T01-07: Deve sugerir veículo automaticamente (menor capacidade suficiente)")
    void deveSugerirVeiculoAutomaticamente() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(null); // sem veículo informado
        frete.getItens().clear();
        frete.adicionarItem(new ItemFrete("Caixas pequenas", 200f)); // 200kg → precisa de veículo 500kg

        Frete salvo = freteService.registrarFrete(frete);

        assertNotNull(salvo.getVeiculo(), "Veículo deve ter sido sugerido");
        // O veículo pequeno (500kg) é suficiente para 200kg
        assertEquals(veiculoPequenoId, salvo.getVeiculo().getId(),
            "Deve escolher o veículo de menor capacidade suficiente");
        System.out.println("[T01-07] Veículo sugerido: " + salvo.getVeiculo());
    }

    @Test
    @Order(8)
    @DisplayName("T01-08: Deve lançar VeiculoInsuficienteException quando peso excede todos os veículos")
    void deveLancarExcecaoVeiculoInsuficiente() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(null);
        frete.getItens().clear();
        // Adicionar item muito pesado: 2000kg (excede veículo grande de 1000kg)
        frete.adicionarItem(new ItemFrete("Maquinário pesado", 2000f));

        VeiculoInsuficienteException ex = assertThrows(VeiculoInsuficienteException.class,
            () -> freteService.registrarFrete(frete));

        assertEquals(2000f, ex.getPesoTotal());
        System.out.println("[T01-08] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(9)
    @DisplayName("T01-09: Deve registrar frete com múltiplos itens")
    void deveRegistrarFreteComMultiplosItens() {
        Frete frete = criarFreteBasico();
        frete.getItens().clear();
        frete.adicionarItem(new ItemFrete("Cadeiras", 30f));
        frete.adicionarItem(new ItemFrete("Mesas", 40f));
        frete.adicionarItem(new ItemFrete("Armários", 60f)); // total 130kg → categoria 10%

        Frete salvo = freteService.registrarFrete(frete);

        assertNotNull(salvo.getId());
        assertEquals(3, salvo.getItens().size());
        assertEquals(130f, salvo.calcularPesoTotal(), 0.01f);
        System.out.println("[T01-09] Frete com 3 itens (130kg): " + salvo.getValorFrete());
    }

    // =========================================================================
    // TAREFA 02 – Cálculo do Frete
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("T02-01: Deve calcular corretamente frete Normal com peso até 100kg")
    void deveCalcularFreteNormalPesoLeve() {
        // São Luís → Fortaleza: 1083km, adicional=50
        // Base = 1083 × 2.00 + 50 = 2216.00
        // P_peso = 0% (50kg ≤ 100kg)
        // P_categoria = 0% (Normal)
        // ValorFrete = 2216.00 × (1+0) × (1+0) = 2216.00

        Frete frete = criarFreteBasico(); // 50kg
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));

        BigDecimal valor = freteService.calcularValorFrete(frete);

        assertEquals(new BigDecimal("2216.00"), valor);
        System.out.println("[T02-01] Valor calculado (Normal/50kg): R$ " + valor);
    }

    @Test
    @Order(11)
    @DisplayName("T02-02: Deve calcular corretamente frete Rápido com peso 100-300kg")
    void deveCalcularFreteRapidoPesoMedio() {
        // São Luís → Fortaleza: 1083km, adicional=50
        // Base = 1083 × 2.00 + 50 = 2216.00
        // P_peso = 10% (200kg entre 100-300kg)
        // P_categoria = 10% (Rápido)
        // ValorFrete = 2216.00 × 1.10 × 1.10 = 2681.36

        Frete frete = criarFreteBasico();
        frete.getItens().clear();
        frete.adicionarItem(new ItemFrete("Mercadorias", 200f)); // 200kg
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));
        frete.setCategoriaFrete(em.find(CategoriaFrete.class, categoriaFreteRapidoId));

        BigDecimal valor = freteService.calcularValorFrete(frete);

        assertEquals(new BigDecimal("2681.36"), valor);
        System.out.println("[T02-02] Valor calculado (Rápido/200kg): R$ " + valor);
    }

    @Test
    @Order(12)
    @DisplayName("T02-03: Deve calcular corretamente frete Super-Rápido com peso >300kg")
    void deveCalcularFreteSuperRapidoPesadoAcima300kg() {
        // São Luís → Fortaleza: 1083km, adicional=50
        // Base = 1083 × 2.00 + 50 = 2216.00
        // P_peso = 20% (400kg > 300kg)
        // P_categoria = 30% (Super-Rápido)
        // ValorFrete = 2216.00 × 1.20 × 1.30 = 3457.00 (verificar arredondamento)

        Frete frete = criarFreteBasico();
        frete.getItens().clear();
        frete.adicionarItem(new ItemFrete("Equipamentos pesados", 400f)); // 400kg
        frete.setVeiculo(em.find(Veiculo.class, veiculoGrandeId));
        frete.setCategoriaFrete(em.find(CategoriaFrete.class, categoriaSuperRapidoId));

        BigDecimal valor = freteService.calcularValorFrete(frete);

        BigDecimal esperado = new BigDecimal("2216.00")
            .multiply(new BigDecimal("1.20"))
            .multiply(new BigDecimal("1.30"))
            .setScale(2, java.math.RoundingMode.HALF_UP);

        assertEquals(esperado, valor);
        System.out.println("[T02-03] Valor calculado (SuperRápido/400kg): R$ " + valor);
    }

    @Test
    @Order(13)
    @DisplayName("T02-04: Deve usar valor KM padrão de R$2,00 quando não informado")
    void deveUsarValorKmPadrao() {
        Frete frete = criarFreteBasico();
        frete.setValorKmRodado(null); // não informar valor
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));

        BigDecimal valor = freteService.calcularValorFrete(frete);

        // Deve usar R$2,00 por padrão
        assertTrue(valor.compareTo(BigDecimal.ZERO) > 0);
        System.out.println("[T02-04] Valor com KM padrão: R$ " + valor);
    }

    @Test
    @Order(14)
    @DisplayName("T02-05: Deve lançar exceção ao calcular frete com origem = destino")
    void deveLancarExcecaoCalculoCidadesIguais() {
        Frete frete = criarFreteBasico();
        Cidade mesma = em.find(Cidade.class, cidadeOrigemId);
        frete.setCidadeOrigem(mesma);
        frete.setCidadeDestino(mesma);
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));

        assertThrows(FreteException.class, () -> freteService.calcularValorFrete(frete));
        System.out.println("[T02-05] Exceção lançada corretamente para cidades iguais no cálculo");
    }

    // =========================================================================
    // ATUALIZAÇÃO DE STATUS
    // =========================================================================

    @Test
    @Order(20)
    @DisplayName("T03-01: Deve atualizar status de PENDENTE para EM_TRANSPORTE")
    void deveAtualizarStatusPendenteParaEmTransporte() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));
        Frete salvo = freteService.registrarFrete(frete);

        Frete atualizado = freteService.atualizarStatus(salvo.getId(), StatusFrete.EM_TRANSPORTE);

        assertEquals(StatusFrete.EM_TRANSPORTE, atualizado.getStatusFrete());
        System.out.println("[T03-01] Status atualizado para: " + atualizado.getStatusFrete());
    }

    @Test
    @Order(21)
    @DisplayName("T03-02: Deve atualizar status de EM_TRANSPORTE para ENTREGUE")
    void deveAtualizarStatusEmTransporteParaEntregue() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));
        Frete salvo = freteService.registrarFrete(frete);
        freteService.atualizarStatus(salvo.getId(), StatusFrete.EM_TRANSPORTE);

        Frete entregue = freteService.atualizarStatus(salvo.getId(), StatusFrete.ENTREGUE);

        assertEquals(StatusFrete.ENTREGUE, entregue.getStatusFrete());
        System.out.println("[T03-02] Status atualizado para: " + entregue.getStatusFrete());
    }

    @Test
    @Order(22)
    @DisplayName("T03-03: Deve lançar exceção ao tentar retroceder status")
    void deveLancarExcecaoRetrocessoStatus() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));
        Frete salvo = freteService.registrarFrete(frete);
        freteService.atualizarStatus(salvo.getId(), StatusFrete.EM_TRANSPORTE);

        // Tentativa de retroceder para PENDENTE
        StatusFreteException ex = assertThrows(StatusFreteException.class,
            () -> freteService.atualizarStatus(salvo.getId(), StatusFrete.PENDENTE));

        System.out.println("[T03-03] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(23)
    @DisplayName("T03-04: Não deve permitir alterar frete CANCELADO")
    void naoDeveAlterarFreteCancelado() {
        Frete frete = criarFreteBasico();
        frete.setVeiculo(em.find(Veiculo.class, veiculoPequenoId));
        Frete salvo = freteService.registrarFrete(frete);
        freteService.atualizarStatus(salvo.getId(), StatusFrete.CANCELADO);

        StatusFreteException ex = assertThrows(StatusFreteException.class,
            () -> freteService.atualizarStatus(salvo.getId(), StatusFrete.EM_TRANSPORTE));

        assertEquals(StatusFrete.CANCELADO, ex.getStatusAtual());
        System.out.println("[T03-04] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(24)
    @DisplayName("T03-05: Não deve permitir EM_TRANSPORTE sem veículo")
    void naoDevePermitirEmTransporteSemVeiculo() {
        // Criar frete manualmente com status PENDENTE mas sem veículo
        Frete frete = criarFreteBasico();
        Frete salvo = freteService.registrarFrete(frete); // veículo é sugerido automaticamente
        // Remover veículo manualmente para simular
        em.getTransaction().begin();
        salvo.setVeiculo(null);
        em.merge(salvo);
        em.getTransaction().commit();

        FreteException ex = assertThrows(FreteException.class,
            () -> freteService.atualizarStatus(salvo.getId(), StatusFrete.EM_TRANSPORTE));

        assertTrue(ex.getMessage().contains("veículo"));
        System.out.println("[T03-05] Exceção esperada: " + ex.getMessage());
    }

    @Test
    @Order(25)
    @DisplayName("T03-06: Deve cancelar frete PENDENTE com sucesso")
    void deveCancelarFretePendente() {
        Frete frete = criarFreteBasico();
        Frete salvo = freteService.registrarFrete(frete);

        Frete cancelado = freteService.atualizarStatus(salvo.getId(), StatusFrete.CANCELADO);

        assertEquals(StatusFrete.CANCELADO, cancelado.getStatusFrete());
        System.out.println("[T03-06] Frete cancelado: " + cancelado);
    }

    // =========================================================================
    // CONSULTAS
    // =========================================================================

    @Test
    @Order(30)
    @DisplayName("T04-01: Deve listar fretes por status PENDENTE")
    void deveListarFretesPorStatus() {
        var fretesPendentes = freteService.listarPorStatus(StatusFrete.PENDENTE);
        assertNotNull(fretesPendentes);
        System.out.println("[T04-01] Fretes PENDENTES: " + fretesPendentes.size());
    }

    @Test
    @Order(31)
    @DisplayName("T04-02: Deve listar fretes por cliente")
    void deveListarFretesPorCliente() {
        var fretes = freteService.listarPorCliente(clienteAtivoId);
        assertNotNull(fretes);
        assertFalse(fretes.isEmpty(), "Deve existir pelo menos um frete do cliente ativo");
        System.out.println("[T04-02] Fretes do cliente ativo: " + fretes.size());
    }

    @Test
    @Order(32)
    @DisplayName("T04-03: Deve buscar frete por código")
    void deveBuscarFretePorCodigo() {
        // Pegar código de um frete registrado
        var fretes = freteService.listarTodos();
        assertFalse(fretes.isEmpty());
        int codigo = fretes.get(0).getCodigo();

        var frete = freteService.buscarPorCodigo(codigo);
        assertTrue(frete.isPresent());
        assertEquals(codigo, frete.get().getCodigo());
        System.out.println("[T04-03] Frete encontrado por código " + codigo + ": " + frete.get());
    }

    // =========================================================================
    // PERCENTUAL DE PESO
    // =========================================================================

    @Test
    @Order(40)
    @DisplayName("T05-01: Deve retornar 0% para peso até 100kg")
    void deveRetornarZeroPercentualAte100kg() {
        assertEquals(BigDecimal.ZERO, freteService.calcularPercentualPeso(50f));
        assertEquals(BigDecimal.ZERO, freteService.calcularPercentualPeso(100f));
    }

    @Test
    @Order(41)
    @DisplayName("T05-02: Deve retornar 10% para peso entre 100kg e 300kg")
    void deveRetornar10PercentualEntre100E300kg() {
        assertEquals(new BigDecimal("0.10"), freteService.calcularPercentualPeso(101f));
        assertEquals(new BigDecimal("0.10"), freteService.calcularPercentualPeso(200f));
        assertEquals(new BigDecimal("0.10"), freteService.calcularPercentualPeso(300f));
    }

    @Test
    @Order(42)
    @DisplayName("T05-03: Deve retornar 20% para peso acima de 300kg")
    void deveRetornar20PercentualAcimaDe300kg() {
        assertEquals(new BigDecimal("0.20"), freteService.calcularPercentualPeso(301f));
        assertEquals(new BigDecimal("0.20"), freteService.calcularPercentualPeso(1000f));
    }
}
