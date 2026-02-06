# Food Delivery API

API RESTful construída com Spring Boot 3 e Java 17 para gerenciar pedidos em uma rede de restaurantes. O sistema cobre clientes, fidelidade, pedidos, pagamentos e fila da cozinha, obedecendo às regras descritas em `requisitos.md`.

## Tecnologias principais

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation, Security)
- Banco em memória H2
- Gradle

## Executando o projeto

Pré-requisitos:

- Java 17 instalado e configurado
- Gradle Wrapper (já incluso)

Passos:

```bash
cd food-delivery
./gradlew bootRun
```

No Windows, utilize `gradlew.bat`:

```bash
cd food-delivery
./gradlew.bat bootRun
```

O serviço ficará disponível em `http://localhost:8080`.

A console H2 pode ser acessada em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:fooddb`).

## Endpoints principais

### Clientes

- `POST /api/v1/customers`
  - Cria um cliente com nome, e-mail único e tier de fidelidade (`BASIC`, `VIP`, `VIP_PLUS`).
- `GET /api/v1/customers/{id}`
  - Retorna os dados do cliente com pontos acumulados.
- `GET /api/v1/customers`
  - Lista todos os clientes.

### Pedidos

- `POST /api/v1/orders`
  - Cria pedido com itens, modificadores e regras de fidelidade. Calcula subtotal, desconto, frete e total. Cria tarefa na cozinha em estado `NA_FILA`.
- `GET /api/v1/orders/{id}`
  - Consulta detalhes do pedido (itens, totais, fidelidade, status e job da cozinha).
- `PUT /api/v1/orders/{id}/dispatch`
  - Marca pedido como `SAIU_PARA_ENTREGA` (somente quando a cozinha finalizar a tarefa).
- `PUT /api/v1/orders/{id}/deliver`
  - Marca pedido como `ENTREGUE`, confirma pagamento `CASH` e concede pontos de fidelidade (1 ponto a cada R$10 do total).

### Cozinha

- `GET /api/v1/kitchen/jobs`
  - Lista todas as tarefas da cozinha.
- `PUT /api/v1/kitchen/jobs/{id}/start`
  - Altera status para `EM_PREPARO` e registra início.
- `PUT /api/v1/kitchen/jobs/{id}/finish`
  - Altera status para `PRONTO` e registra finalização.

## Regras de negócio implementadas

- Frete fixo de R$10 salvo para clientes VIP/VIP+ sob as regras descritas:
  - VIP possui frete grátis e 5% de desconto em pedidos acima de R$30.
  - VIP+ possui frete grátis e 10% de desconto em qualquer pedido.
- Modificadores de item podem alterar (ou não) o preço final.
- Pontos de fidelidade podem ser resgatados para desconto (1 ponto = R$1); sistema evita resgatar mais pontos do que disponíveis.
- Entrega expressa (`EXPRESS`) permitida apenas para clientes VIP ou VIP+.
- Fluxo de estados do pedido: `CRIADO` → `SAIU_PARA_ENTREGA` → `ENTREGUE` (validando pré-condições).
- Cozinha opera com estados `NA_FILA`, `EM_PREPARO`, `PRONTO` e sincroniza com pedidos para permitir despacho.

## Testes automatizados

Foram adicionados testes de integração (`OrderApiIntegrationTest`) que cobrem:

- Fluxo completo de criação, preparo e entrega de pedido com cliente VIP+.
- Validação das regras de restrição para entrega expressa.

Execute os testes com:

```bash
./gradlew test
```

## Próximos passos sugeridos

- Autenticação/Autorização para proteger os endpoints.
- Persistência externa (PostgreSQL/MySQL) configurando propriedades em produção.
- Documentação Swagger/OpenAPI.
- Observabilidade (metrics/tracing) para monitoramento em produção.
