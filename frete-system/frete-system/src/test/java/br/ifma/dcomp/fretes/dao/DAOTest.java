package br.ifma.dcomp.fretes.dao;

import br.ifma.dcomp.fretes.model.*;
import br.ifma.dcomp.fretes.model.enums.StatusFrete;
import br.ifma.dcomp.fretes.service.BaseFreteTest;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a camada DAO (Etapa 02).
 * Verifica as operações CRUD e consultas personalizadas.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("DAO Genérico e DAOs Específicos - Testes")
public class DAOTest extends BaseFreteTest {

    // =========================================================================
    // ClienteDAO
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("DAO-01: ClienteDAO deve listar apenas clientes ativos")
    void clienteDaoDeveListarAtivos() {
        ClienteDAO dao = new ClienteDAO(em);
        List<Cliente> ativos = dao.listarAtivos();
        assertFalse(ativos.isEmpty());
        ativos.forEach(c -> assertTrue(c.isAtivo(), "Todos devem ser ativos"));
        System.out.println("[DAO-01] Clientes ativos: " + ativos.size());
    }

    @Test
    @Order(2)
    @DisplayName("DAO-02: ClienteDAO deve buscar por CPF")
    void clienteDaoBuscarPorCpf() {
        ClienteDAO dao = new ClienteDAO(em);
        Optional<Cliente> cliente = dao.buscarPorCpf("111.222.333-44");
        assertTrue(cliente.isPresent());
        assertEquals("Elen Sousa", cliente.get().getNome());
        System.out.println("[DAO-02] Cliente por CPF: " + cliente.get());
    }

    @Test
    @Order(3)
    @DisplayName("DAO-03: ClienteDAO deve contar todos os clientes")
    void clienteDaoContar() {
        ClienteDAO dao = new ClienteDAO(em);
        long total = dao.contar();
        assertTrue(total >= 2, "Deve haver pelo menos 2 clientes cadastrados");
        System.out.println("[DAO-03] Total de clientes: " + total);
    }

    @Test
    @Order(4)
    @DisplayName("DAO-04: ClienteDAO deve buscar por nome parcial")
    void clienteDaoBuscarPorNome() {
        ClienteDAO dao = new ClienteDAO(em);
        List<Cliente> resultado = dao.buscarPorNome("Maria");
        assertFalse(resultado.isEmpty());
        System.out.println("[DAO-04] Clientes com 'Maria': " + resultado.size());
    }

    // =========================================================================
    // VeiculoDAO
    // =========================================================================

    @Test
    @Order(5)
    @DisplayName("DAO-05: VeiculoDAO deve listar veículos com capacidade suficiente")
    void veiculoDaoListarComCapacidade() {
        VeiculoDAO dao = new VeiculoDAO(em);
        List<Veiculo> veiculos = dao.listarVeiculosComCapacidade(300f);
        assertFalse(veiculos.isEmpty());
        veiculos.forEach(v -> assertTrue(v.getPesoMaximo() >= 300,
            "Todos devem ter capacidade >= 300kg"));
        // Deve estar ordenado do menor para o maior
        for (int i = 1; i < veiculos.size(); i++) {
            assertTrue(veiculos.get(i).getPesoMaximo() >= veiculos.get(i - 1).getPesoMaximo());
        }
        System.out.println("[DAO-05] Veículos com capacidade >= 300kg: " + veiculos.size());
    }

    @Test
    @Order(6)
    @DisplayName("DAO-06: VeiculoDAO deve sugerir veículo de menor capacidade suficiente")
    void veiculoDaoSugerirVeiculo() {
        VeiculoDAO dao = new VeiculoDAO(em);
        Optional<Veiculo> sugerido = dao.sugerirVeiculo(200f);
        assertTrue(sugerido.isPresent());
        // Veículo pequeno tem 500kg (suficiente para 200kg) e é menor que o grande (1000kg)
        assertEquals(veiculoPequenoId, sugerido.get().getId());
        System.out.println("[DAO-06] Veículo sugerido para 200kg: " + sugerido.get());
    }

    @Test
    @Order(7)
    @DisplayName("DAO-07: VeiculoDAO deve buscar por placa")
    void veiculoDaoBuscarPorPlaca() {
        VeiculoDAO dao = new VeiculoDAO(em);
        Optional<Veiculo> v = dao.buscarPorPlaca("SLZ-0001");
        assertTrue(v.isPresent());
        assertEquals("SLZ-0001", v.get().getNumeroPlaca());
        System.out.println("[DAO-07] Veículo por placa: " + v.get());
    }

    // =========================================================================
    // DistanciaDAO
    // =========================================================================

    @Test
    @Order(8)
    @DisplayName("DAO-08: DistanciaDAO deve buscar distância entre cidades")
    void distanciaDaoBuscarEntreCidades() {
        DistanciaDAO dao = new DistanciaDAO(em);
        Optional<Distancia> dist = dao.buscarPorOrigemDestino(cidadeOrigemId, cidadeDestinoId);
        assertTrue(dist.isPresent());
        assertEquals(1083, dist.get().getQuilometros());
        System.out.println("[DAO-08] Distância SLZ->Fortaleza: " + dist.get().getQuilometros() + " km");
    }

    @Test
    @Order(9)
    @DisplayName("DAO-09: DistanciaDAO deve retornar vazio para par sem cadastro")
    void distanciaDaoRetornarVazioSemCadastro() {
        DistanciaDAO dao = new DistanciaDAO(em);
        // Fortaleza → Teresina não está cadastrada
        Optional<Distancia> dist = dao.buscarPorOrigemDestino(cidadeDestinoId, cidadeTerceiraId);
        assertFalse(dist.isPresent());
        System.out.println("[DAO-09] Distância não cadastrada: vazio = " + dist.isEmpty());
    }

    // =========================================================================
    // FreteDAO
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("DAO-10: FreteDAO deve listar fretes por status")
    void freteDaoListarPorStatus() {
        FreteDAO dao = new FreteDAO(em);
        List<Frete> pendentes = dao.listarPorStatus(StatusFrete.PENDENTE);
        assertNotNull(pendentes);
        System.out.println("[DAO-10] Fretes PENDENTES: " + pendentes.size());
    }

    @Test
    @Order(11)
    @DisplayName("DAO-11: FreteDAO deve gerar próximo código")
    void freteDaoProximoCodigo() {
        FreteDAO dao = new FreteDAO(em);
        int codigo = dao.proximoCodigo();
        assertTrue(codigo >= 1, "Código deve ser >= 1");
        System.out.println("[DAO-11] Próximo código de frete: " + codigo);
    }

    // =========================================================================
    // CidadeDAO
    // =========================================================================

    @Test
    @Order(12)
    @DisplayName("DAO-12: CidadeDAO deve listar cidades por UF")
    void cidadeDaoListarPorUF() {
        CidadeDAO dao = new CidadeDAO(em);
        List<Cidade> cidades = dao.listarPorUF("MA");
        assertFalse(cidades.isEmpty());
        cidades.forEach(c -> assertEquals("MA", c.getUf()));
        System.out.println("[DAO-12] Cidades do MA: " + cidades.size());
    }

    // =========================================================================
    // GenericDAO - operações CRUD
    // =========================================================================

    @Test
    @Order(13)
    @DisplayName("DAO-13: Deve salvar e recuperar entidade via DAO genérico")
    void genericDaoSalvarERecuperar() {
        CategoriaFreteDAO dao = new CategoriaFreteDAO(em);
        long antes = dao.contar();

        em.getTransaction().begin();
        CategoriaFrete nova = new CategoriaFrete("Econômico", "Entrega econômica", 0.0f);
        dao.salvar(nova);
        em.getTransaction().commit();

        assertNotNull(nova.getId());
        assertTrue(dao.contar() > antes);
        assertTrue(dao.existe(nova.getId()));

        Optional<CategoriaFrete> recuperada = dao.buscarPorId(nova.getId());
        assertTrue(recuperada.isPresent());
        assertEquals("Econômico", recuperada.get().getNome());
        System.out.println("[DAO-13] Entidade salva e recuperada: " + recuperada.get());
    }

    @Test
    @Order(14)
    @DisplayName("DAO-14: Deve atualizar entidade via DAO genérico")
    void genericDaoAtualizar() {
        CategoriaFreteDAO dao = new CategoriaFreteDAO(em);

        em.getTransaction().begin();
        CategoriaFrete cat = new CategoriaFrete("Teste", "Desc", 0.05f);
        dao.salvar(cat);
        em.getTransaction().commit();

        em.getTransaction().begin();
        cat.setNome("Teste Atualizado");
        dao.atualizar(cat);
        em.getTransaction().commit();

        Optional<CategoriaFrete> atualizada = dao.buscarPorId(cat.getId());
        assertTrue(atualizada.isPresent());
        assertEquals("Teste Atualizado", atualizada.get().getNome());
        System.out.println("[DAO-14] Entidade atualizada: " + atualizada.get());
    }

    @Test
    @Order(15)
    @DisplayName("DAO-15: Deve remover entidade via DAO genérico")
    void genericDaoRemover() {
        CategoriaFreteDAO dao = new CategoriaFreteDAO(em);

        em.getTransaction().begin();
        CategoriaFrete cat = new CategoriaFrete("Para Remover", "Temp", 0.0f);
        dao.salvar(cat);
        em.getTransaction().commit();

        Long id = cat.getId();
        assertTrue(dao.existe(id));

        em.getTransaction().begin();
        dao.removerPorId(id);
        em.getTransaction().commit();

        assertFalse(dao.existe(id));
        System.out.println("[DAO-15] Entidade removida com sucesso. ID: " + id);
    }
}
