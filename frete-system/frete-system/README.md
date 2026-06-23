# Sistema de Fretes - DCOMP/IFMA
## Laboratório de Banco de Dados - Atividade 05 / Etapa 03
**Entrega:** 23-06-2026

---

## Estrutura do Projeto

```
frete-system/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/br/ifma/dcomp/fretes/
    │   │   ├── model/
    │   │   │   ├── enums/StatusFrete.java
    │   │   │   ├── PessoaFisica.java      (superclasse abstrata - herança JOINED)
    │   │   │   ├── Cliente.java
    │   │   │   ├── Funcionario.java
    │   │   │   ├── Dependente.java
    │   │   │   ├── Filial.java
    │   │   │   ├── TipoVeiculo.java
    │   │   │   ├── Veiculo.java
    │   │   │   ├── Cidade.java
    │   │   │   ├── Distancia.java
    │   │   │   ├── CategoriaFrete.java
    │   │   │   ├── ItemFrete.java
    │   │   │   └── Frete.java
    │   │   ├── dao/
    │   │   │   ├── GenericDAO.java        (interface genérica)
    │   │   │   ├── GenericDAOImpl.java    (implementação abstrata)
    │   │   │   ├── ClienteDAO.java
    │   │   │   ├── FuncionarioDAO.java
    │   │   │   ├── FilialDAO.java
    │   │   │   ├── VeiculoDAO.java
    │   │   │   ├── CidadeDAO.java
    │   │   │   ├── DistanciaDAO.java
    │   │   │   ├── CategoriaFreteDAO.java
    │   │   │   ├── ItemFreteDAO.java
    │   │   │   ├── TipoVeiculoDAO.java
    │   │   │   ├── DependenteDAO.java
    │   │   │   └── FreteDAO.java
    │   │   ├── service/
    │   │   │   └── FreteService.java      (serviço principal)
    │   │   ├── exception/
    │   │   │   ├── FreteException.java
    │   │   │   ├── StatusFreteException.java
    │   │   │   └── VeiculoInsuficienteException.java
    │   │   └── util/
    │   │       └── JPAUtil.java
    │   └── resources/META-INF/
    │       └── persistence.xml            (H2 + MySQL)
    └── test/
        └── java/br/ifma/dcomp/fretes/
            ├── service/
            │   ├── BaseFreteTest.java     (popula o banco antes dos testes)
            │   └── FreteServiceTest.java  (testes da camada de serviço)
            └── dao/
                └── DAOTest.java           (testes da camada DAO)
```

---

## Como executar

### Pré-requisitos
- Java 17+
- Maven 3.8+

### Compilar e testar (banco H2 em memória)
```bash
cd frete-system
mvn clean test
```

### Usar MySQL
Edite `src/main/resources/META-INF/persistence.xml` e ajuste usuário/senha.
No código de teste, troque a persistence unit em `JPAUtil.getFactory()`.

---

## Etapas implementadas

### Etapa 01 – Entidades e Mapeamentos JPA
- Herança `JOINED`: `PessoaFisica` → `Cliente` e `Funcionario`
- Associações mapeadas: `@OneToMany`, `@ManyToOne`, `@OneToOne`, `@ManyToMany`
- Enum `StatusFrete` com lógica de transição

### Etapa 02 – Camada DAO Genérica
- Interface `GenericDAO<T, ID>` com operações CRUD
- Classe abstrata `GenericDAOImpl` com implementação base via JPA
- DAOs específicos com consultas JPQL customizadas

### Etapa 03 – Serviço de Cadastro de Frete

**Tarefa 01 – Registrar Frete** (`FreteService.registrarFrete`)
- Validação de cliente obrigatório e ativo
- Validação de cidades (origem ≠ destino)
- Verificação de distância cadastrada
- Mínimo de 1 item no frete
- Status inicial `PENDENTE`
- Sugestão automática do veículo de menor capacidade suficiente
- Lança `VeiculoInsuficienteException` se nenhum veículo atender

**Tarefa 02 – Cálculo do Frete** (`FreteService.calcularValorFrete`)
```
ValorFrete = (D × VKM + AD) × (1 + P_peso) × (1 + P_categoria)

D   = distância em km
VKM = R$ 2,00/km (padrão)
AD  = adicional fixo da distância
P_peso:
  ≤ 100kg  → 0%
  100-300kg → 10%
  > 300kg   → 20%
P_categoria = percentualAdicional da CategoriaFrete
```

**Atualização de Status** (`FreteService.atualizarStatus`)
- Não permite retrocesso de status
- CANCELADO não pode ser alterado
- `EM_TRANSPORTE` exige veículo associado e status `PENDENTE`
- Lança `StatusFreteException` com mensagem descritiva

### Etapa 04 – Testes
- `BaseFreteTest`: popula banco H2 com dados reais antes dos testes
- `FreteServiceTest`: 20+ testes cobrindo registro, cálculo, status e consultas
- `DAOTest`: 15 testes cobrindo operações CRUD e consultas específicas

---

## Referência
- Diagrama de classes: Figura 01 do enunciado
- Repositório de referência: https://github.com/jcpinheiro/labbd-jpa-hibernate-2023
