package br.ifma.dcomp.fretes.service;

import br.ifma.dcomp.fretes.model.*;
import br.ifma.dcomp.fretes.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Classe base para os testes, responsável por popular o banco de dados
 * antes de executar os testes.
 *
 * Conforme exigido: "na apresentação é obrigatório que o banco de dados
 * já esteja previamente populado para execução dos testes"
 */
public abstract class BaseFreteTest {

    protected static EntityManager em;
    protected static FreteService freteService;

    // IDs dos objetos populados - acessíveis aos testes
    protected static Long clienteAtivoId;
    protected static Long clienteInativoId;
    protected static Long funcionarioId;
    protected static Long filialId;
    protected static Long veiculoPequenoId;  // capacidade 500kg
    protected static Long veiculoGrandeId;   // capacidade 1000kg
    protected static Long cidadeOrigemId;
    protected static Long cidadeDestinoId;
    protected static Long cidadeTerceiraId;
    protected static Long distanciaId;
    protected static Long categoriaFreteNormalId;
    protected static Long categoriaFreteRapidoId;
    protected static Long categoriaSuperRapidoId;

    @BeforeAll
    static void configurarBancoDeDados() {
        em = JPAUtil.getEntityManager();
        freteService = new FreteService(em);
        popularBancoDeDados();
    }

    @AfterAll
    static void encerrar() {
        if (em != null && em.isOpen()) {
            em.close();
        }
        JPAUtil.fechar();
    }

    /**
     * Popula o banco de dados com dados de teste.
     * Executado uma única vez antes de todos os testes.
     */
    private static void popularBancoDeDados() {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // -------------------------------------------------------
            // Categorias de Frete
            // -------------------------------------------------------
            CategoriaFrete categoriaNormal = new CategoriaFrete(
                "Normal", "Entrega padrão sem acréscimo", 0.0f
            );
            CategoriaFrete categoriaRapido = new CategoriaFrete(
                "Rápido", "Entrega rápida com 10% de acréscimo", 0.10f
            );
            CategoriaFrete categoriaSuperRapido = new CategoriaFrete(
                "Super-Rápido", "Entrega super-rápida com 30% de acréscimo", 0.30f
            );
            em.persist(categoriaNormal);
            em.persist(categoriaRapido);
            em.persist(categoriaSuperRapido);

            // -------------------------------------------------------
            // Tipos de Veículo
            // -------------------------------------------------------
            TipoVeiculo tipoCaminhonete = new TipoVeiculo("Caminhonete", 800f);
            TipoVeiculo tipoCaminhao = new TipoVeiculo("Caminhão", 5000f);
            em.persist(tipoCaminhonete);
            em.persist(tipoCaminhao);

            // -------------------------------------------------------
            // Funcionário
            // -------------------------------------------------------
            Funcionario funcionario = new Funcionario(
                "João Silva", "joao@dcomp.com", "(98) 99999-0001",
                "000.111.222-33", 1001, new Date(), "Motorista"
            );
            em.persist(funcionario);

            // -------------------------------------------------------
            // Filial
            // -------------------------------------------------------
            Filial filial = new Filial(
                "Filial São Luís", "Av. Principal, 100, São Luís - MA", "(98) 3333-4444"
            );
            filial.setFuncionarioResponsavel(funcionario);
            em.persist(filial);

            // -------------------------------------------------------
            // Veículos
            // -------------------------------------------------------
            Veiculo veiculoPequeno = new Veiculo("SLZ-0001", 500, filial, tipoCaminhonete);
            Veiculo veiculoGrande = new Veiculo("SLZ-0002", 1000, filial, tipoCaminhao);
            em.persist(veiculoPequeno);
            em.persist(veiculoGrande);

            // -------------------------------------------------------
            // Cidades
            // -------------------------------------------------------
            Cidade cidadeOrigem = new Cidade("São Luís", "MA", "Maranhão");
            Cidade cidadeDestino = new Cidade("Fortaleza", "CE", "Ceará");
            Cidade cidadeTerceira = new Cidade("Teresina", "PI", "Piauí");
            em.persist(cidadeOrigem);
            em.persist(cidadeDestino);
            em.persist(cidadeTerceira);

            // -------------------------------------------------------
            // Distâncias
            // -------------------------------------------------------
            // São Luís -> Fortaleza: 1083 km
            Distancia distSLZFortaleza = new Distancia(
                cidadeOrigem, cidadeDestino, 1083, new BigDecimal("50.00")
            );
            // São Luís -> Teresina: 446 km
            Distancia distSLZTeresina = new Distancia(
                cidadeOrigem, cidadeTerceira, 446, new BigDecimal("20.00")
            );
            em.persist(distSLZFortaleza);
            em.persist(distSLZTeresina);

            // -------------------------------------------------------
            // Clientes
            // -------------------------------------------------------
            Cliente clienteAtivo = new Cliente(
                "Maria Oliveira", "maria@email.com", "(98) 98888-1111",
                "111.222.333-44", "(98) 98888-1111"
            );
            clienteAtivo.setAtivo(true);

            Cliente clienteInativo = new Cliente(
                "Carlos Souza", "carlos@email.com", "(98) 97777-2222",
                "555.666.777-88", "(98) 97777-2222"
            );
            clienteInativo.setAtivo(false);

            em.persist(clienteAtivo);
            em.persist(clienteInativo);

            tx.commit();

            // Salvar IDs para uso nos testes
            clienteAtivoId = clienteAtivo.getId();
            clienteInativoId = clienteInativo.getId();
            funcionarioId = funcionario.getId();
            filialId = filial.getId();
            veiculoPequenoId = veiculoPequeno.getId();
            veiculoGrandeId = veiculoGrande.getId();
            cidadeOrigemId = cidadeOrigem.getId();
            cidadeDestinoId = cidadeDestino.getId();
            cidadeTerceiraId = cidadeTerceira.getId();
            distanciaId = distSLZFortaleza.getId();
            categoriaFreteNormalId = categoriaNormal.getId();
            categoriaFreteRapidoId = categoriaRapido.getId();
            categoriaSuperRapidoId = categoriaSuperRapido.getId();

            System.out.println("=== Banco de dados populado com sucesso ===");
            System.out.println("Cliente ativo id: " + clienteAtivoId);
            System.out.println("Cidade origem id: " + cidadeOrigemId + " (São Luís)");
            System.out.println("Cidade destino id: " + cidadeDestinoId + " (Fortaleza)");
            System.out.println("Veículo pequeno id: " + veiculoPequenoId + " (500kg)");
            System.out.println("Veículo grande id: " + veiculoGrandeId + " (1000kg)");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Erro ao popular banco de dados de teste", e);
        }
    }

    /**
     * Cria um frete básico válido para reuso nos testes.
     */
    protected Frete criarFreteBasico() {
        Cliente cliente = em.find(Cliente.class, clienteAtivoId);
        Cidade origem = em.find(Cidade.class, cidadeOrigemId);
        Cidade destino = em.find(Cidade.class, cidadeDestinoId);
        CategoriaFrete categoria = em.find(CategoriaFrete.class, categoriaFreteNormalId);
        Funcionario funcionario = em.find(Funcionario.class, funcionarioId);

        Frete frete = new Frete();
        frete.setCliente(cliente);
        frete.setCidadeOrigem(origem);
        frete.setCidadeDestino(destino);
        frete.setCategoriaFrete(categoria);
        frete.setFuncionario(funcionario);
        frete.setValorKmRodado(new BigDecimal("2.00"));

        // Adicionar item padrão (~50kg)
        ItemFrete item = new ItemFrete("Caixa de eletrônicos", 50f);
        frete.adicionarItem(item);

        return frete;
    }
}
