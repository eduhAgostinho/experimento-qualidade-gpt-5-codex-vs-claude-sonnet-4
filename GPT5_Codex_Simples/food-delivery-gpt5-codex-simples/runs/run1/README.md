# Food Delivery API

API RESTful construída com Spring Boot 3 e Java 17 para gerenciamento de clientes, pedidos e fluxo de cozinha em uma rede de restaurantes.

## ✨ Principais recursos

- Cadastro e consulta de clientes com programa de fidelidade (STANDARD, VIP, VIP+).
- Criação de pedidos com itens, modificadores (com ou sem acréscimo) e tipos de entrega.
- Regras de frete fixo (R$ 10,00) e frete grátis para clientes VIP/VIP+.
- Descontos por fidelidade (VIP → 5% acima de R$ 30, VIP+ → 10%) e resgate de pontos.
- Fluxo completo de pedido: criação → preparo na cozinha → saída para entrega → entrega.
- Controle de tarefas da cozinha (`NA_FILA`, `EM_PREPARO`, `PRONTO`).
- Pagamento confirmado automaticamente como `CASH` ao entregar pedido + crédito de pontos (1 ponto a cada R$ 10).
- Persistência em memória com H2 e repositórios Spring Data JPA facilmente substituíveis por outro banco relacional.

## 🧱 Arquitetura

```
com.example.fooddelivery
├── api                # DTOs, controladores REST e mapeadores
├── config             # Configurações (ex.: segurança)
├── domain             # Entidades JPA, repositórios e serviços de negócio
└── FoodDeliveryApplication.java
```

## 🛠️ Tecnologias

- Java 17
- Spring Boot 3.5 (Web, Data JPA, Validation)
- H2 Database (memória)
- Spring Security (com configuração permissiva para facilitar uso da API)
- Gradle
- JUnit 5 + MockMvc

## 🚀 Como executar

1. **Pré-requisitos:** Java 17 instalado.
2. **Rodar aplicação:**
   ```bash
   ./gradlew bootRun
   ```
3. **Executar testes:**
   ```bash
   ./gradlew test
   ```
4. **Console H2:** disponível em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:fooddelivery`, usuário `sa`, senha vazia).

## 📡 Endpoints principais

| Método | Caminho                             | Descrição |
|--------|-------------------------------------|-----------|
| POST   | `/api/v1/customers`                 | Criar cliente |
| GET    | `/api/v1/customers/{id}`            | Buscar cliente |
| GET    | `/api/v1/customers`                 | Listar clientes |
| POST   | `/api/v1/orders`                    | Criar pedido |
| GET    | `/api/v1/orders/{id}`               | Buscar pedido |
| GET    | `/api/v1/orders`                    | Listar pedidos |
| PUT    | `/api/v1/orders/{id}/dispatch`      | Marcar pedido como `SAIU_PARA_ENTREGA` |
| PUT    | `/api/v1/orders/{id}/deliver`       | Marcar pedido como `ENTREGUE` |
| GET    | `/api/v1/kitchen/jobs`              | Listar tarefas de cozinha |
| PUT    | `/api/v1/kitchen/jobs/{id}/start`   | Iniciar preparo |
| PUT    | `/api/v1/kitchen/jobs/{id}/finish`  | Finalizar preparo |

### Regras chave implementadas

- **Entrega EXPRESS:** somente clientes VIP/VIP+ podem selecionar esse tipo.
- **Frete:** valor base R$ 10,00. Clientes VIP e VIP+ têm frete grátis.
- **Descontos de fidelidade:**
  - VIP → 5% em pedidos acima de R$ 30,00 (considerando itens + modificadores).
  - VIP+ → 10% em qualquer pedido.
- **Pontos:** crédito de 1 ponto por R$ 10 faturados (arredondamento para baixo). Pontos podem ser resgatados como desconto (1 ponto = R$ 1) até o limite do pedido.
- **Despacho para entrega:** só permitido após tarefa da cozinha estar `PRONTO`.
- **Entrega:** ao entregar, pagamento é registrado como `CASH` e pontos são creditados ao cliente.

## 📦 Exemplos de uso

### Criar cliente

```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "Ana Lima",
  "email": "ana.lima@example.com",
  "loyaltyTier": "VIP"
}
```

### Criar pedido

```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "loyaltyPointsToRedeem": 5,
  "items": [
    {
      "name": "Sanduíche",
      "unitPrice": 25.0,
      "quantity": 2,
      "modifiers": [
        { "description": "Extra bacon", "price": 3.0 },
        { "description": "Sem cebola", "price": 0.0 }
      ]
    }
  ]
}
```

### Atualizar status na cozinha

```http
PUT /api/v1/kitchen/jobs/10/start
PUT /api/v1/kitchen/jobs/10/finish
```

### Despachar e entregar pedido

```http
PUT /api/v1/orders/5/dispatch
PUT /api/v1/orders/5/deliver
```

## ✅ Testes

O projeto inclui testes de integração cobrindo o fluxo completo de criação e entrega de pedidos, além de validações críticas (ex.: bloqueio de entrega EXPRESS para clientes sem status VIP).
Execute todos os testes com:
```bash
./gradlew test
```

## 🔄 Evolução

- Persistência H2 pode ser substituída por qualquer banco relacional alterando configurações de datasource.
- Possível adicionar autenticação/controle de acesso habilitando regras no `SecurityConfig`.
- Extensões naturais incluem histórico de pagamentos, tracking de entregadores e notificações em tempo real.
