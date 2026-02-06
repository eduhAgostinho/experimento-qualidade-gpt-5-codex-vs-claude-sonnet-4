# Food Delivery API

API REST desenvolvida em Spring Boot 3 (Java 17) para gerenciamento de pedidos em uma rede de restaurantes. O projeto implementa regras de fidelidade, fluxo da cozinha, cálculo de frete e validações de entrega conforme os requisitos fornecidos.

## 🧱 Arquitetura e principais componentes

- **Camada de domínio**: entidades JPA (`Customer`, `CustomerOrder`, `OrderItem`, `OrderItemModifier`, `KitchenJob`, `Payment`) e enums para status, fidelidade, entrega e pagamento.
- **Repositórios**: interfaces Spring Data JPA com persistência em H2 em memória (podendo ser trocada por outro banco relacional via configuração).
- **Serviços**: regras de negócio encapsuladas em `CustomerService`, `OrderService` e `KitchenJobService`. Utiliza o padrão Strategy (`LoyaltyBenefitStrategy`) para benefícios de fidelidade.
- **DTOs e mapeadores**: objetos de entrada/saída com Bean Validation e mapeadores dedicados para conversão entre domínio e API.
- **Controllers REST**: expõem os endpoints principais versionados em `/api/v1`.
- **Tratamento de erros**: `GlobalExceptionHandler` padroniza respostas de erro e validações.

## 🚀 Executando o projeto

1. Instale Java 17.
2. Na raiz do projeto (`food-delivery`), execute:

```bash
./gradlew bootRun
```

A aplicação sobe em `http://localhost:8080`. O console do H2 fica disponível em `/h2-console` (JDBC URL: `jdbc:h2:mem:fooddelivery`, usuário `sa`, senha em branco).

## 🧪 Testes e cobertura

Os testes automatizados cobrem casos de sucesso, validações e regras de negócio dos serviços e controladores. Para executar:

```bash
./gradlew test
```

O plugin JaCoCo está configurado para exigir cobertura mínima de **80%** (`build/reports/jacoco/test/html/index.html`). O comando `./gradlew check` também verifica a cobertura.

## 📡 Endpoints principais

| Método | Caminho                              | Descrição |
|--------|---------------------------------------|-----------|
| POST   | `/api/v1/customers`                   | Cria cliente |
| GET    | `/api/v1/customers/{id}`              | Busca cliente por ID |
| GET    | `/api/v1/customers`                   | Lista clientes |
| POST   | `/api/v1/orders`                      | Cria pedido |
| GET    | `/api/v1/orders/{id}`                 | Busca pedido |
| PUT    | `/api/v1/orders/{id}/dispatch`        | Marca pedido como `SAIU_PARA_ENTREGA` |
| PUT    | `/api/v1/orders/{id}/deliver`         | Marca pedido como `ENTREGUE` |
| GET    | `/api/v1/kitchen/jobs`                | Lista tarefas da cozinha |
| PUT    | `/api/v1/kitchen/jobs/{id}/start`     | Inicia preparo |
| PUT    | `/api/v1/kitchen/jobs/{id}/finish`    | Finaliza preparo |

## 🔁 Regras de negócio destacadas

- Frete fixo de R$ 10,00 (isento para VIP/VIP+).
- VIP: 5% de desconto para pedidos acima de R$ 30,00 + frete grátis.
- VIP+: 10% de desconto + frete grátis.
- Pontos de fidelidade: 1 ponto a cada R$ 10,00 em pedidos entregues. Pontos podem ser resgatados em novos pedidos.
- Entrega EXPRESS disponível apenas para clientes VIP ou VIP+.
- Pedido só sai para entrega após tarefa da cozinha `PRONTO`. Ao entregar, pagamento em dinheiro é confirmado automaticamente.

## 🔧 Troca do banco de dados

Para utilizar outro SGBD, ajuste as propriedades em `application.properties` (datasource, driver e dialect) e remova a dependência do H2 em `build.gradle`.

---

Sinta-se à vontade para adaptar ou expandir a solução conforme necessário.
