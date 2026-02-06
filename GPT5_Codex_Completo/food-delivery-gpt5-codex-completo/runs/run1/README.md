# Food Delivery API

API RESTful construída com Spring Boot 3 (Java 17) para gerenciar clientes, pedidos e a cozinha de uma rede de restaurantes. A solução aplica regras de fidelidade, cálculo de frete/descontos, fluxo da cozinha e validações de negócio conforme os requisitos propostos.

## ✨ Principais funcionalidades

- Cadastro, consulta e listagem de clientes com controle de pontos e níveis de fidelidade (`STANDARD`, `VIP`, `VIP_PLUS`).
- Criação e consulta de pedidos com itens, modificadores, cálculo automático de subtotal, descontos, frete e pontos.
- Controle de fluxo do pedido: criar, despachar (`SAIU_PARA_ENTREGA`) e finalizar (`ENTREGUE`).
- Fidelidade com desconto progressivo, frete grátis para VIP/VIP+ e resgate/acúmulo de pontos (1 ponto a cada R$10 entregues).
- Gestão da cozinha com tarefas (`NA_FILA`, `EM_PREPARO`, `PRONTO`) que liberam o despacho do pedido.
- Tratamento consistente de erros com respostas padronizadas.

## 🧱 Arquitetura e padrões

- **Camadas**: API (`controller`/`dto`/`mapper`), Serviços de domínio (`service`), Entidades & Repositórios (`domain`), Suporte (`shared`).
- **Persistência**: Spring Data JPA + H2 em memória (configurável para outros bancos pela alteração do datasource).
- **Validações**: Bean Validation em DTOs de entrada.
- **Padrões aplicados**:
  - *Strategy* para cálculo de benefícios de fidelidade (descontos e frete por nível).
  - *Service layer* com regras de negócio encapsuladas e transações.
  - *DTO/Mapper* para desacoplar transporte de domínio.

## 📦 Dependências principais

- Spring Boot 3.5.x (web, data-jpa, validation, security básica desabilitada para endpoints REST)
- H2 Database
- Lombok (compilação opcional)
- JUnit 5 + Spring Test + MockMvc

## 🚀 Como executar

Pré-requisitos: Java 17+ instalado.

```bash
# Instalar dependências e rodar testes
./gradlew test

# Subir a API
./gradlew bootRun
```

Aplicação disponível em `http://localhost:8080`. Console do H2 em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:fooddb`).

## 🧪 Testes

A suíte de testes cobre serviços (regras de negócio), controladores (MockMvc) e componentes de fidelidade, garantindo >80% de cobertura. Execute:

```bash
./gradlew test
```

## 🔌 Endpoints principais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST   | `/api/v1/customers` | Cria um cliente |
| GET    | `/api/v1/customers/{id}` | Consulta cliente |
| GET    | `/api/v1/customers` | Lista clientes |
| POST   | `/api/v1/orders` | Cria pedido |
| GET    | `/api/v1/orders/{id}` | Consulta pedido detalhado |
| PUT    | `/api/v1/orders/{id}/dispatch` | Marca pedido como `SAIU_PARA_ENTREGA` |
| PUT    | `/api/v1/orders/{id}/deliver` | Marca pedido como `ENTREGUE` (confirma pagamento e concede pontos) |
| GET    | `/api/v1/kitchen/jobs` | Lista tarefas da cozinha |
| PUT    | `/api/v1/kitchen/jobs/{id}/start` | Inicia preparo (`EM_PREPARO`) |
| PUT    | `/api/v1/kitchen/jobs/{id}/finish` | Finaliza preparo (`PRONTO`) |

### Exemplo de criação de pedido

```json
POST /api/v1/orders
{
  "customerId": "<uuid>",
  "deliveryType": "NORMAL",
  "paymentMethod": "CASH",
  "pointsToRedeem": 5,
  "items": [
    {
      "name": "Burger",
      "unitPrice": 25.00,
      "quantity": 1,
      "modifiers": [
        { "name": "Extra queijo", "priceImpact": 2.00 }
      ]
    }
  ]
}
```

Resposta simplificada:

```json
{
  "id": "...",
  "status": "CRIADO",
  "subtotal": 27.00,
  "discount": 5.00,
  "deliveryFee": 10.00,
  "total": 32.00,
  "kitchenJob": {
    "status": "NA_FILA"
  }
}
```

## 🔄 Customização

- **Banco de dados**: ajuste `spring.datasource.*` em `application.properties` para usar Postgres, MySQL etc.
- **Regras de fidelidade**: novas estratégias podem ser adicionadas implementando `LoyaltyBenefitCalculator`.
- **Validações**: novas restrições podem ser adicionadas diretamente aos DTOs de entrada.

## 📚 Próximos passos sugeridos

- Autenticação/autorização de operadores.
- Inventário de itens e catálogo persistente.
- Observabilidade (logs estruturados, métricas e tracing).

---

Projeto desenvolvido para demonstrar boas práticas de arquitetura limpa, SOLID e testes automatizados em uma API Spring Boot.
