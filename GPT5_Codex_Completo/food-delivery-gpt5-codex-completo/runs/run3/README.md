# Food Delivery API

API REST para gerenciamento de pedidos de uma rede de restaurantes, construída com Spring Boot 3 (Java 17) e banco em memória H2. O projeto segue princípios de Clean Code, SOLID e aplica padrões de projeto como Strategy e Factory para cálculo de benefícios de fidelidade.

## Recursos principais

- Cadastro e consulta de clientes com fidelidade (Regular, VIP, VIP+).
- Criação de pedidos com itens, modificadores, programa de pontos e cálculo automático de descontos.
- Fluxo de entrega com validações de status (`CRIADO`, `SAIU_PARA_ENTREGA`, `ENTREGUE`).
- Integração com a cozinha para acompanhamento de tarefas (`NA_FILA`, `EM_PREPARO`, `PRONTO`).
- Benefícios de fidelidade com cálculo de frete, descontos e pontos acumulados.
- Persistência H2 configurada para fácil troca por outro banco relacional.

## Endpoints

| Verbo | Caminho | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/customers` | Cadastra novo cliente |
| `GET` | `/api/v1/customers/{id}` | Busca cliente por ID |
| `GET` | `/api/v1/customers` | Lista clientes |
| `POST` | `/api/v1/orders` | Cria novo pedido |
| `GET` | `/api/v1/orders/{id}` | Consulta pedido |
| `GET` | `/api/v1/orders` | Lista pedidos |
| `PUT` | `/api/v1/orders/{id}/dispatch` | Marca pedido como `SAIU_PARA_ENTREGA` |
| `PUT` | `/api/v1/orders/{id}/deliver` | Marca pedido como `ENTREGUE` e confirma pagamento |
| `GET` | `/api/v1/kitchen/jobs` | Lista tarefas da cozinha |
| `PUT` | `/api/v1/kitchen/jobs/{id}/start` | Inicia preparo (status `EM_PREPARO`) |
| `PUT` | `/api/v1/kitchen/jobs/{id}/finish` | Finaliza preparo (status `PRONTO`) |

## Executando o projeto

> Pré-requisitos: JDK 17+ e acesso ao Gradle Wrapper incluso.

```bash
./gradlew bootRun
```

A aplicação sobe em `http://localhost:8080`. O console H2 fica disponível em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:fooddelivery`).

## Testes e cobertura

Os testes podem ser executados com:

```bash
./gradlew test
```

O relatório de cobertura (JaCoCo) é gerado em `build/reports/jacoco/test/html`. A task `check` já valida o mínimo de 80% de cobertura global.

## Estrutura de pacotes

- `api` – DTOs, mapeadores, controllers e tratamentos de erro.
- `domain` – Entidades JPA, enums, exceções e regras de fidelidade.
- `service` – Casos de uso, orquestrando repositórios, fidelidade e cozinha.

## Troca do banco de dados

Para utilizar outro banco relacional, ajuste as propriedades em `src/main/resources/application.properties` e inclua o driver correspondente no `build.gradle`. O restante da camada de persistência utiliza Spring Data JPA e permanece inalterado.

## Fidelidade

- `VIP`: frete grátis e 5% de desconto em pedidos acima de R$ 30.
- `VIP+`: frete grátis e 10% de desconto.
- Pontos: 1 ponto a cada R$ 10 pagos e podem ser usados como desconto (1 ponto = R$ 1).
- Entregas expressas disponíveis apenas para clientes VIP ou VIP+.
