# Restaurant

![Java](https://img.shields.io/badge/Java-25-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen) ![CI](https://github.com/ruanmarvila/restaurant/actions/workflows/ci.yaml/badge.svg) ![Licença](https://img.shields.io/badge/license-MIT-lightgrey)

[English](README.md) | **Português**

API backend para a operação de um restaurante: mesas, cardápio, pedidos, fluxo da cozinha, contas e pagamentos. Construída como um **monolito modular** com Spring Boot e Spring Modulith, com o schema do PostgreSQL gerenciado pelo Flyway.

---

# Índice

- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
  - [Decisões de Projeto](#decisões-de-projeto)
- [Modelo de Domínio](#modelo-de-domínio)
  - [Regras de Negócio](#regras-de-negócio)
- [Convenções da API](#convenções-da-api)

---

## Tecnologias

| Tecnologias | Finalidade |
| :---------- | :--------- |
| Java 25 | Linguagem de programação |
| Spring Boot | Framework |
| Spring Web | Controllers REST |
| Spring Data JPA (Hibernate) | ORM e repositórios |
| Spring Modulith | Estrutura dos módulos verificada por teste|
| Spring Cloud OpenFeign | Cliente do gateway de pagamento externo |
| Bean Validation | Validação de DTO |
| Flyway | Migração de banco |
| PostgreSQL | Banco de dados |
| Spring Boot Actuator | endpoint de verificação de integridade |
| springdoc-openapi | Swagger UI |
| JUnit 5 e Mockito | Testes unitários |
| Testcontainers | Testes de integração contra um banco PostgreSQL real |
| Docker e Docker Compose | Conteinerização |
| GitHub Actions | CI |
| Maven | Construtor e gerenciador de dependências |

---

## Arquitetura

A aplicação é uma única unidade de deploy dividida em módulos por domínio de negócio. Cada módulo expõe uma API pequena na raiz do pacote e mantém todo o resto em um pacote `internal`.

```mermaid
flowchart LR
    payments --> orders
    orders --> tables
    orders --> products
    payments --> core
    orders --> core
    tables --> core
    products --> core
```

```
.
├── src/
│   ├── main/
│   │   ├── java/dev/ruancmm/restaurant/
│   │   │   ├── core/        exceções compartilhadas e tratamento global de erros
│   │   │   ├── tables/      TableApi, TableSummary + internal/
│   │   │   ├── products/    ProductApi, ProductSummary + internal/
│   │   │   ├── orders/      OrderApi, BillSummary + internal/
│   │   │   └── payments/    somente internal/ (nenhum outro módulo depende dele)
```

| Módulo | API pública | Responsabilidade |
|---|---|---|
| `tables` | `TableApi`, `TableSummary` | cadastro e ocupação das mesas |
| `products` | `ProductApi`, `ProductSummary` | categorias, produtos e disponibilidade |
| `orders` | `OrderApi`, `BillSummary` | pedidos, itens, fluxo da cozinha, fechamento de conta |
| `payments` | nenhuma | tentativas de pagamento e integração com o gateway |

Regras que mantêm as fronteiras de pé:

1. Entidades nunca atravessam a fronteira de um módulo. Os outros módulos são referenciados por id (`tableId`, `productId`, `orderId`).
2. Dados de outro módulo são lidos pela API dele, em lote (`findAllByIds`), para evitar consultas N+1.
3. As classes de `internal` são package-private, então o compilador também bloqueia o acesso de fora.
4. O `ModularityTest` chama `ApplicationModules.verify()` e falha diante de ciclos de dependência ou acesso a tipos internos.
5. As chaves estrangeiras continuam no schema do banco, mesmo onde o JPA não mapeia mais o relacionamento.

### Decisões de projeto

- As entidades validam o próprio estado. Não há setters públicos: as mudanças passam por métodos com nome de intenção (`occupy`, `release`, `deactivate`, `changeStatus`).
- Os itens do pedido guardam o preço unitário e o nome do produto no momento do pedido, então mudanças posteriores no catálogo não alteram pedidos antigos.
- Os status são guardados como `VARCHAR` com restrição `CHECK` e mapeados com `@Enumerated(EnumType.STRING)`.
- Dinheiro é `NUMERIC(10,2)` no banco e `BigDecimal` no Java. Datas e horas são `TIMESTAMPTZ`.
- O Hibernate roda com validação de schema, e o Flyway é o dono do schema.
- As chamadas ao gateway de pagamento passam por uma classe de tradução, então o resto do código nunca lida com texto ou JSON específico do gateway.

---

## Modelo de domínio

```mermaid
erDiagram
    PRODUCT_CATEGORIES ||--o{ PRODUCTS : contains
    RESTAURANT_TABLES ||--o{ ORDERS : seats
    ORDERS ||--o{ ORDER_ITEMS : has
    PRODUCTS ||--o{ ORDER_ITEMS : "ordered as"
    ORDERS ||--o{ PAYMENTS : "paid by"
    ORDERS ||--o| BILL_CLOSINGS : "closed with"
```

Ciclo de vida do item do pedido:

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> IN_PREPARATION
    PENDING --> CANCELED
    IN_PREPARATION --> READY
    IN_PREPARATION --> CANCELED
    READY --> DELIVERED
    DELIVERED --> [*]
    CANCELED --> [*]
```

O pedido começa como `OPEN` e passa a `CLOSED` quando a conta é fechada.

### Regras de negócio

1. Um pedido só pode ser aberto em uma mesa `FREE`, que passa a `OCCUPIED`.
2. Itens só podem ser adicionados enquanto o pedido está `OPEN` e apenas para produtos disponíveis.
3. As mudanças de status do item seguem as transições acima e são validadas pela entidade. Itens cancelados são ignorados na conta.
4. A conta só pode ser fechada quando nenhum item está `PENDING`, `IN_PREPARATION` ou `READY`.
5. O pagamento exige uma conta fechada. Um pagamento aprovado libera a mesa.

---

## Convenções da API

| Status | Significado |
|---|---|
| `201` | recurso criado |
| `400` | tipo ou valor de parâmetro inválido (por exemplo, um valor de enum desconhecido) |
| `404` | recurso não encontrado |
| `409` | conflito com o estado atual, com uma regra de negócio ou com uma restrição de unicidade |
| `422` | corpo da requisição inválido |

Todo erro usa o mesmo corpo:

```json
{
  "timestamp": "2026-12-25T12:00:00Z",
  "status": 409,
  "error": "CONFLICT",
  "messages": ["Table 10 cannot change from OCCUPIED to INACTIVE"]
}
```

---