# Food Delivery API

Uma API REST desenvolvida em Spring Boot (Java 17) para gerenciamento de pedidos em uma rede de restaurantes.

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Validation (Bean Validation)**
- **H2 Database** (In-Memory)
- **Lombok**
- **Gradle**

## 📋 Funcionalidades

### Gestão de Clientes
- Criação de clientes com níveis de fidelidade (REGULAR, VIP, VIP+)
- Sistema de pontos de fidelidade
- Descontos automáticos baseados no nível de fidelidade

### Gestão de Pedidos
- Criação de pedidos com múltiplos itens
- Cálculo automático de totais, descontos e frete
- Controle de status: `CRIADO` → `SAIU_PARA_ENTREGA` → `ENTREGUE`
- Tipos de entrega: `NORMAL` e `EXPRESS` (apenas para VIP/VIP+)

### Sistema de Cozinha
- Controle de tarefas da cozinha
- Status: `NA_FILA` → `EM_PREPARO` → `PRONTO`
- Pedidos só saem para entrega quando prontos

### Sistema de Fidelidade
- **VIP**: 5% desconto em pedidos acima de R$30 + frete grátis
- **VIP+**: 10% desconto + frete grátis
- 1 ponto de fidelidade a cada R$10 gastos
- Promoção automática baseada em pontos

## 🏗️ Arquitetura

```
src/main/java/com/example/food_delivery/
├── controller/          # Endpoints REST
├── dto/                # Data Transfer Objects
│   ├── request/        # DTOs de entrada
│   └── response/       # DTOs de saída
├── entity/             # Entidades JPA
├── enums/              # Enumerações
├── exception/          # Tratamento de exceções
├── mapper/             # Conversores Entity ↔ DTO
├── repository/         # Repositórios Spring Data JPA
└── service/            # Regras de negócio
```

## 🔧 Configuração e Execução

### Pré-requisitos
- Java 17
- Gradle

### Executando a aplicação

1. **Clone o repositório**
```bash
git clone <repository-url>
cd food-delivery/runs/run3
```

2. **Execute a aplicação**
```bash
./gradlew bootRun
```

3. **A aplicação estará disponível em:**
- API: `http://localhost:8080`
- Console H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:fooddelivery`
  - User: `sa`
  - Password: `password`

## 📚 Endpoints da API

### Clientes

#### Criar Cliente
```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao@email.com",
  "phone": "(11) 99999-9999",
  "address": "Rua das Flores, 123",
  "loyaltyLevel": "REGULAR"
}
```

#### Buscar Cliente
```http
GET /api/v1/customers/{id}
```

#### Listar Todos os Clientes
```http
GET /api/v1/customers
```

### Pedidos

#### Criar Pedido
```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "items": [
    {
      "name": "Pizza Margherita",
      "description": "Pizza com molho de tomate, mussarela e manjericão",
      "unitPrice": 35.90,
      "quantity": 1,
      "modifiers": "Extra queijo",
      "modifiersPrice": 5.00
    }
  ]
}
```

#### Buscar Pedido
```http
GET /api/v1/orders/{id}
```

#### Marcar como Saiu para Entrega
```http
PUT /api/v1/orders/{id}/dispatch
```

#### Marcar como Entregue
```http
PUT /api/v1/orders/{id}/deliver
```

### Cozinha

#### Listar Todas as Tarefas
```http
GET /api/v1/kitchen/jobs
```

#### Iniciar Preparo
```http
PUT /api/v1/kitchen/jobs/{id}/start
```

#### Finalizar Preparo
```http
PUT /api/v1/kitchen/jobs/{id}/finish
```

## 📊 Modelo de Dados

### Customer (Cliente)
- `id`: Long (Primary Key)
- `name`: String (Nome)
- `email`: String (Email único)
- `phone`: String (Telefone)
- `address`: String (Endereço)
- `loyaltyLevel`: Enum (REGULAR, VIP, VIP_PLUS)
- `loyaltyPoints`: Integer (Pontos de fidelidade)

### Order (Pedido)
- `id`: Long (Primary Key)
- `customer`: Customer (Cliente)
- `status`: Enum (CRIADO, SAIU_PARA_ENTREGA, ENTREGUE)
- `deliveryType`: Enum (NORMAL, EXPRESS)
- `paymentStatus`: Enum (PENDING, CASH, CONFIRMED)
- `itemsTotal`: BigDecimal (Total dos itens)
- `discount`: BigDecimal (Desconto aplicado)
- `shippingFee`: BigDecimal (Taxa de entrega)
- `totalAmount`: BigDecimal (Valor total)

### OrderItem (Item do Pedido)
- `id`: Long (Primary Key)
- `order`: Order (Pedido)
- `name`: String (Nome do item)
- `description`: String (Descrição)
- `unitPrice`: BigDecimal (Preço unitário)
- `quantity`: Integer (Quantidade)
- `modifiers`: String (Modificadores em JSON)
- `modifiersPrice`: BigDecimal (Preço dos modificadores)
- `totalPrice`: BigDecimal (Preço total calculado)

### KitchenJob (Tarefa da Cozinha)
- `id`: Long (Primary Key)
- `order`: Order (Pedido)
- `status`: Enum (NA_FILA, EM_PREPARO, PRONTO)
- `notes`: String (Observações)
- `startedAt`: LocalDateTime (Iniciado em)
- `finishedAt`: LocalDateTime (Finalizado em)

## 🔍 Regras de Negócio

### Sistema de Fidelidade
1. **Pontos**: 1 ponto a cada R$10 gastos (concedidos na entrega)
2. **Níveis**: 
   - VIP: 500+ pontos
   - VIP+: 1000+ pontos
3. **Benefícios VIP**: 5% desconto em pedidos > R$30 + frete grátis
4. **Benefícios VIP+**: 10% desconto + frete grátis

### Entrega Express
- Disponível apenas para clientes VIP e VIP+
- Validação no momento da criação do pedido

### Fluxo de Status
1. **Pedido**: CRIADO → SAIU_PARA_ENTREGA → ENTREGUE
2. **Cozinha**: NA_FILA → EM_PREPARO → PRONTO
3. **Restrições**: 
   - Pedido só sai para entrega se cozinha estiver PRONTO
   - Pagamento confirmado automaticamente na entrega

### Cálculo de Preços
- **Frete**: R$10,00 (grátis para VIP/VIP+)
- **Desconto VIP**: 5% em pedidos > R$30
- **Desconto VIP+**: 10% sempre
- **Total**: (Itens + Modificadores) - Desconto + Frete

## 🧪 Exemplos de Uso

### Fluxo Completo

1. **Criar um cliente**
2. **Criar um pedido** para o cliente
3. **Iniciar preparo** na cozinha
4. **Finalizar preparo** na cozinha
5. **Marcar pedido como saiu para entrega**
6. **Marcar pedido como entregue** (pontos concedidos automaticamente)

### Exemplo de Resposta - Pedido Completo

```json
{
  "id": 1,
  "customer": {
    "id": 1,
    "name": "João Silva",
    "email": "joao@email.com",
    "loyaltyLevel": "VIP",
    "loyaltyPoints": 650
  },
  "items": [
    {
      "id": 1,
      "name": "Pizza Margherita",
      "unitPrice": 35.90,
      "quantity": 1,
      "modifiersPrice": 5.00,
      "totalPrice": 40.90
    }
  ],
  "kitchenJob": {
    "id": 1,
    "status": "PRONTO",
    "startedAt": "2025-01-01T10:30:00",
    "finishedAt": "2025-01-01T10:45:00"
  },
  "status": "SAIU_PARA_ENTREGA",
  "deliveryType": "NORMAL",
  "paymentStatus": "PENDING",
  "itemsTotal": 40.90,
  "discount": 2.05,
  "shippingFee": 0.00,
  "totalAmount": 38.85
}
```

## 🚨 Tratamento de Erros

A API retorna erros padronizados com os seguintes códigos:

- **400 Bad Request**: Dados inválidos ou validação falhou
- **404 Not Found**: Recurso não encontrado
- **409 Conflict**: Estado inválido para operação
- **500 Internal Server Error**: Erro interno do servidor

### Exemplo de Resposta de Erro

```json
{
  "timestamp": "2025-01-01T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Customer not found with id: 999",
  "path": "/api/v1/orders"
}
```

## 📈 Melhorias Futuras

- [ ] Implementação de autenticação e autorização
- [ ] Cache com Redis
- [ ] Métricas com Micrometer
- [ ] Documentação com OpenAPI/Swagger
- [ ] Testes automatizados (unitários e integração)
- [ ] Containerização com Docker
- [ ] Pipeline CI/CD
- [ ] Logs estruturados
- [ ] Monitoramento e observabilidade

---

**Desenvolvido com ❤️ usando Spring Boot**