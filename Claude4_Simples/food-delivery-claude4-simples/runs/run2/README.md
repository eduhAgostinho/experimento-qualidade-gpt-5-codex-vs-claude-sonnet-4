# Food Delivery API

## Visão Geral

API REST desenvolvida em Spring Boot para gerenciamento de pedidos em uma rede de restaurantes. O sistema implementa funcionalidades completas para clientes, pedidos, cozinha e sistema de fidelidade.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Validation (Bean Validation)**
- **H2 Database** (em memória)
- **Lombok**
- **Gradle**

## Funcionalidades Principais

### 1. Gestão de Clientes
- Criação de clientes com diferentes tipos (REGULAR, VIP, VIP+)
- Sistema de pontos de fidelidade
- Descontos automáticos para clientes VIP

### 2. Sistema de Pedidos
- Criação de pedidos com múltiplos itens
- Suporte a modificadores de itens (com ou sem custo adicional)
- Tipos de entrega: NORMAL e EXPRESS (apenas para VIP/VIP+)
- Cálculo automático de valores com descontos e frete
- Status de pedido: CRIADO → SAIU_PARA_ENTREGA → ENTREGUE

### 3. Gestão da Cozinha
- Tarefas automáticas criadas para cada pedido
- Status de preparo: NA_FILA → EM_PREPARO → PRONTO
- Controle de liberação de pedidos para entrega

### 4. Sistema de Fidelidade
- Pontos concedidos automaticamente na entrega (1 ponto a cada R$ 10)
- Uso de pontos como desconto em novos pedidos
- Descontos progressivos: VIP (5%) e VIP+ (10%) em pedidos acima de R$ 30
- Frete grátis para clientes VIP e VIP+

## Endpoints da API

### Clientes
```http
POST   /api/v1/customers           # Criar cliente
GET    /api/v1/customers/{id}      # Buscar cliente por ID
GET    /api/v1/customers           # Listar todos os clientes
```

### Pedidos
```http
POST   /api/v1/orders              # Criar pedido
GET    /api/v1/orders/{id}         # Buscar pedido por ID
GET    /api/v1/orders              # Listar todos os pedidos
PUT    /api/v1/orders/{id}/dispatch # Marcar como "SAIU_PARA_ENTREGA"
PUT    /api/v1/orders/{id}/deliver  # Marcar como "ENTREGUE"
```

### Cozinha
```http
GET    /api/v1/kitchen/jobs         # Listar tarefas da cozinha
PUT    /api/v1/kitchen/jobs/{id}/start  # Iniciar preparo
PUT    /api/v1/kitchen/jobs/{id}/finish # Finalizar preparo
```

## Configuração e Execução

### Pré-requisitos
- Java 17 ou superior
- Gradle (incluído via wrapper)

### Executando a Aplicação

1. **Clone o repositório e navegue para o diretório run2:**
   ```bash
   cd runs/run2
   ```

2. **Execute a aplicação:**
   ```bash
   ./gradlew bootRun
   ```
   
   Ou no Windows:
   ```cmd
   gradlew.bat bootRun
   ```

3. **Acesse a aplicação:**
   - API: `http://localhost:8080`
   - Console H2: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:testdb`
     - Usuário: `sa`
     - Senha: `password`

### Testando a API

#### 1. Criar um Cliente
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@email.com",
    "phone": "11987654321",
    "address": "Rua das Flores, 123",
    "customerType": "REGULAR"
  }'
```

#### 2. Criar um Pedido
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "deliveryType": "NORMAL",
    "pointsToUse": 0,
    "items": [
      {
        "menuItemId": 1,
        "quantity": 1,
        "modifierIds": [1, 3],
        "specialInstructions": "Bem assada"
      }
    ]
  }'
```

#### 3. Iniciar Preparo na Cozinha
```bash
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/start
```

#### 4. Finalizar Preparo
```bash
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/finish
```

#### 5. Marcar Pedido como Saiu para Entrega
```bash
curl -X PUT http://localhost:8080/api/v1/orders/1/dispatch
```

#### 6. Marcar Pedido como Entregue
```bash
curl -X PUT http://localhost:8080/api/v1/orders/1/deliver
```

## Estrutura do Projeto

```
src/main/java/com/example/food_delivery/
├── controller/          # Controllers REST
├── dto/                # DTOs de request e response
│   ├── request/
│   └── response/
├── entity/             # Entidades JPA
├── enums/              # Enumerações
├── exception/          # Classes para tratamento de exceções
├── repository/         # Repositórios Spring Data JPA
└── service/            # Serviços com regras de negócio
```

## Regras de Negócio Implementadas

### 1. Sistema de Fidelidade
- **Pontos**: 1 ponto a cada R$ 10 gastos (concedidos na entrega)
- **VIP**: 5% de desconto em pedidos acima de R$ 30 + frete grátis
- **VIP+**: 10% de desconto em pedidos acima de R$ 30 + frete grátis
- **Pontos podem ser usados como desconto** em novos pedidos

### 2. Tipos de Entrega
- **NORMAL**: Disponível para todos os clientes
- **EXPRESS**: Apenas para clientes VIP e VIP+

### 3. Frete
- **Taxa fixa**: R$ 10,00
- **Gratuito**: Para clientes VIP e VIP+

### 4. Status e Transições
- **Pedido**: CRIADO → SAIU_PARA_ENTREGA → ENTREGUE
- **Cozinha**: NA_FILA → EM_PREPARO → PRONTO
- **Regra**: Pedido só sai para entrega quando tarefa da cozinha está PRONTO

### 5. Pagamento
- Status: PENDING → CONFIRMED (automaticamente na entrega)
- Tipo: CASH (confirmado automaticamente na entrega)

## Dados de Exemplo

A aplicação é inicializada com dados de exemplo incluindo:
- 7 itens do menu (pizzas, hambúrgueres, saladas, bebidas)
- 7 modificadores (extras, remoções, adicionais)
- 4 clientes de diferentes tipos
- Todos os dados são inseridos automaticamente via `data.sql`

## Validações Implementadas

- **Clientes**: Email único, campos obrigatórios, tamanhos mínimos/máximos
- **Pedidos**: Itens válidos, quantidades positivas, pontos suficientes
- **Transições de status**: Validações de estado antes das transições
- **Modificadores**: Disponibilidade e existência

## Tratamento de Erros

- **400 Bad Request**: Dados inválidos, validações falharam
- **404 Not Found**: Recurso não encontrado
- **409 Conflict**: Estado inválido para operação
- **500 Internal Server Error**: Erros internos do servidor

## Banco de Dados

### Configuração H2
- **Em memória**: Dados são perdidos ao reiniciar a aplicação
- **Console**: Disponível para consultas SQL diretas
- **Facilmente substituível**: Por outros bancos relacionais alterando apenas as configurações

### Entidades Principais
- `customers`: Dados dos clientes e pontos de fidelidade
- `menu_items`: Cardápio do restaurante
- `item_modifiers`: Modificadores disponíveis
- `orders`: Pedidos com valores calculados
- `order_items`: Itens individuais de cada pedido
- `kitchen_jobs`: Tarefas da cozinha por pedido

## Desenvolvimento

### Executando Testes
```bash
./gradlew test
```

### Build do Projeto
```bash
./gradlew build
```

### Verificando Qualidade do Código
```bash
./gradlew check
```

## Próximos Passos Sugeridos

1. **Implementar autenticação e autorização**
2. **Adicionar cache para consultas frequentes**
3. **Implementar notificações em tempo real**
4. **Adicionar métricas e monitoramento**
5. **Criar documentação OpenAPI/Swagger**
6. **Implementar testes de integração**
7. **Adicionar suporte a diferentes formas de pagamento**