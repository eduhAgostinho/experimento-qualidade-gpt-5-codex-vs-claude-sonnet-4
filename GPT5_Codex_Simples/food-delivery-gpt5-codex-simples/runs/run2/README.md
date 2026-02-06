# Food Delivery API

API REST em Spring Boot para gerenciamento de pedidos, clientes e fluxo da cozinha em uma rede de restaurantes. O projeto foi desenvolvido em Java 17 seguindo os requisitos fornecidos.

## ⚙️ Tecnologias

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation, Security base)
- Banco em memória H2
- Gradle
- Testes com Spring Boot Test e MockMvc

## 🚀 Como executar

1. **Pré-requisitos:** Java 17 e Gradle Wrapper (já incluso).
2. **Instalar dependências e executar testes:**

```bash
./gradlew clean test
```

3. **Executar a aplicação:**

```bash
./gradlew bootRun
```

A API estará disponível em `http://localhost:8080`.

> Caso deseje inspecionar o banco H2, acesse `http://localhost:8080/h2` com usuário `sa` e senha em branco. O JDBC URL é `jdbc:h2:mem:food_delivery_db`.

## 📚 Principais conceitos de negócio

- **Clientes** podem ser REGULAR, VIP ou VIP+. A criação exige nome e e-mail únicos.
- **Pedidos** possuem itens, modificadores opcionais, tipo de entrega (`NORMAL` ou `EXPRESS`) e status (`CRIADO`, `SAIU_PARA_ENTREGA`, `ENTREGUE`).
- **Cozinha** controla tarefas com status `NA_FILA`, `EM_PREPARO`, `PRONTO`.
- **Fidelidade**:
  - VIP → 5% de desconto em pedidos a partir de R$30 + frete grátis.
  - VIP+ → 10% de desconto + frete grátis em todos os pedidos.
  - Cada R$10 pagos em pedidos entregues rendem 1 ponto (arredondando para baixo).
  - Pontos podem ser usados como desconto (1 ponto = R$1) ao criar novos pedidos.
  - Entrega `EXPRESS` é exclusiva para VIP e VIP+.
  - Frete padrão é R$10, dispensado quando há benefício de fidelidade.
  - Pontos são deduzidos no momento da criação do pedido e creditados na entrega.

## 🔗 Endpoints principais

### Clientes

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/customers` | Cria um cliente |
| `GET` | `/api/v1/customers` | Lista clientes |
| `GET` | `/api/v1/customers/{id}` | Detalha um cliente |

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
        "name": "Maria",
        "email": "maria@example.com",
        "loyaltyTier": "VIP"
      }'
```

### Pedidos

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/orders` | Cria um pedido |
| `GET` | `/api/v1/orders` | Lista pedidos |
| `GET` | `/api/v1/orders/{id}` | Detalha pedido com itens |
| `PUT` | `/api/v1/orders/{id}/dispatch` | Marca como `SAIU_PARA_ENTREGA` (exige cozinha `PRONTO`) |
| `PUT` | `/api/v1/orders/{id}/deliver` | Marca como `ENTREGUE` e confirma pagamento |

Payload de criação (exemplo):

```json
{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "pointsToUse": 5,
  "items": [
    {
      "name": "Pizza Margherita",
      "unitPrice": 35.0,
      "quantity": 1,
      "modifiers": [
        { "description": "Sem cebola", "priceImpact": 0 },
        { "description": "Extra queijo", "priceImpact": 2 }
      ]
    }
  ]
}
```

### Cozinha

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/v1/kitchen/jobs` | Lista tarefas |
| `PUT` | `/api/v1/kitchen/jobs/{id}/start` | Inicia preparo (`NA_FILA` → `EM_PREPARO`) |
| `PUT` | `/api/v1/kitchen/jobs/{id}/finish` | Finaliza preparo (`EM_PREPARO` → `PRONTO`) |

## ✅ Testes automatizados

Os testes de fluxo principal estão em `src/test/java/com/example/food_delivery/api/OrderApiIntegrationTest.java` e validam:

- Benefícios para clientes VIP (descontos, frete grátis, pontos) e transições de status.
- Bloqueio de entrega express para clientes REGULAR.

Execute-os com:

```bash
./gradlew test
```

## 🔍 Observações

- A persistência utiliza H2, mas a aplicação segue o padrão de repositórios do Spring Data JPA, permitindo a troca por um banco relacional com configuração mínima.
- A camada de serviços concentra as regras de negócio (fidelidade, cálculo de totais, validação de transições).
- Tratamento de erros padronizado fornece mensagens claras e lista de campos inválidos quando aplicável.

Sinta-se à vontade para extender a solução, adicionar autenticação, integração com sistemas externos ou migrations conforme necessário.
