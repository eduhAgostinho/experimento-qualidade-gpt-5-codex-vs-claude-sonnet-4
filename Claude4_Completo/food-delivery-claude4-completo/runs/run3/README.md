# Food Delivery API

Uma API REST completa para sistema de delivery de comida desenvolvida com Spring Boot 3.5.6 e Java 17.

## 📋 Funcionalidades

### 🧑‍💼 Gestão de Clientes
- ✅ Cadastro de clientes
- ✅ Busca por ID e email
- ✅ Sistema de fidelidade com níveis (Normal, VIP, VIP+)
- ✅ Pontos de fidelidade automáticos

### 🍕 Sistema de Pedidos
- ✅ Criação de pedidos com múltiplos itens
- ✅ Modificadores de itens (extras, remoções)
- ✅ Cálculo automático de preços e descontos
- ✅ Tipos de entrega (Normal e Express)
- ✅ Uso de pontos de fidelidade como desconto

### 👨‍🍳 Gestão da Cozinha
- ✅ Fila de tarefas por prioridade
- ✅ Status de preparo (Na Fila → Em Preparo → Pronto)
- ✅ Tempo estimado de preparo

### 🚚 Logística de Entrega
- ✅ Status de pedido (Criado → Saiu para Entrega → Entregue)
- ✅ Confirmação automática de pagamento
- ✅ Liberação de pontos de fidelidade na entrega

## 🏗️ Arquitetura

### Tecnologias Utilizadas
- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Web**
- **Spring Validation**
- **H2 Database** (desenvolvimento)
- **Lombok**
- **JUnit 5 + Mockito** (testes)

### Padrões Implementados
- **Repository Pattern** - Abstração da camada de dados
- **DTO Pattern** - Objetos de transferência para entrada/saída
- **Builder Pattern** - Construção fluente de objetos
- **Strategy Pattern** - Cálculo de descontos de fidelidade
- **Clean Architecture** - Separação clara de responsabilidades

### Estrutura do Projeto
```
src/
├── main/java/com/example/food_delivery/
│   ├── controller/          # Controllers REST
│   ├── dto/                 # DTOs de request/response
│   ├── domain/              # Entidades e enums
│   ├── exception/           # Exceções customizadas
│   ├── repository/          # Repositories JPA
│   ├── service/             # Lógica de negócio
│   └── FoodDeliveryApplication.java
├── main/resources/
│   ├── application.properties
│   └── data.sql            # Dados iniciais
└── test/java/              # Testes unitários e integração
```

## 🚀 Como Executar

### Pré-requisitos
- Java 17 ou superior
- Gradle 7.0 ou superior

### Executando o Projeto

1. **Clone o repositório:**
```bash
git clone <repository-url>
cd food-delivery-claude4-completo/runs/run3
```

2. **Execute o projeto:**
```bash
./gradlew bootRun
```

3. **Acesse a aplicação:**
- API: http://localhost:8080
- Console H2: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (vazio)

### Executando os Testes
```bash
# Todos os testes
./gradlew test

# Relatório de cobertura
./gradlew test jacocoTestReport
```

## 📊 Cobertura de Testes

O projeto possui **mais de 80% de cobertura de testes**, incluindo:
- ✅ Testes unitários dos services
- ✅ Testes das entidades de domínio
- ✅ Testes de integração dos controllers
- ✅ Testes de cenários de erro e casos de borda

## 📡 Endpoints da API

### 👥 Clientes

#### Criar Cliente
```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao@email.com",
  "phoneNumber": "11999999999",
  "address": "Rua A, 123"
}
```

#### Buscar Cliente por ID
```http
GET /api/v1/customers/{id}
```

#### Listar Clientes (Paginado)
```http
GET /api/v1/customers?page=0&size=10&sort=name,asc
```

#### Buscar Cliente por Email
```http
GET /api/v1/customers/email/{email}
```

### 🛒 Pedidos

#### Criar Pedido
```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "deliveryAddress": "Rua B, 456",
  "loyaltyPointsToUse": 10.00,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "specialInstructions": "Sem cebola",
      "modifierIds": [1, 3]
    }
  ]
}
```

#### Buscar Pedido por ID
```http
GET /api/v1/orders/{id}
```

#### Listar Pedidos (Paginado)
```http
GET /api/v1/orders?page=0&size=10&sort=createdAt,desc
```

#### Despachar Pedido
```http
PUT /api/v1/orders/{id}/dispatch
```

#### Entregar Pedido
```http
PUT /api/v1/orders/{id}/deliver
```

### 👨‍🍳 Cozinha

#### Listar Todas as Tarefas
```http
GET /api/v1/kitchen/jobs
```

#### Listar Tarefas na Fila
```http
GET /api/v1/kitchen/jobs/queue
```

#### Listar Tarefas em Preparo
```http
GET /api/v1/kitchen/jobs/in-preparation
```

#### Iniciar Preparo
```http
PUT /api/v1/kitchen/jobs/{id}/start
```

#### Finalizar Preparo
```http
PUT /api/v1/kitchen/jobs/{id}/finish
```

## 🎯 Regras de Negócio

### Sistema de Fidelidade
- **Normal**: Sem benefícios especiais
- **VIP** (500+ pontos): 5% desconto em pedidos >R$30 + frete grátis
- **VIP+** (1000+ pontos): 10% desconto em pedidos >R$30 + frete grátis

### Pontos de Fidelidade
- 1 ponto a cada R$10 gastos
- Liberados apenas quando pedido é entregue
- Podem ser usados como desconto em novos pedidos

### Entrega
- **Frete**: R$10,00 (grátis para VIP/VIP+)
- **Express**: Apenas para clientes VIP/VIP+
- **Status**: Criado → Saiu para Entrega → Entregue

### Cozinha
- Tarefas ordenadas por prioridade e ordem de chegada
- Express tem prioridade alta
- Pedidos só saem para entrega quando cozinha termina

## 🔧 Configuração

### Banco de Dados
```properties
# Para usar PostgreSQL em produção
spring.datasource.url=jdbc:postgresql://localhost:5432/fooddelivery
spring.datasource.username=user
spring.datasource.password=password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### Profiles
```bash
# Desenvolvimento (H2)
./gradlew bootRun

# Produção (PostgreSQL)
./gradlew bootRun --args='--spring.profiles.active=prod'
```

## 📝 Exemplos de Uso

### Fluxo Completo

1. **Criar um cliente:**
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Maria Santos",
    "email": "maria@email.com",
    "phoneNumber": "11888888888",
    "address": "Av. Principal, 100"
  }'
```

2. **Criar um pedido:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "deliveryType": "NORMAL",
    "items": [
      {
        "menuItemId": 1,
        "quantity": 1,
        "modifierIds": [1]
      }
    ]
  }'
```

3. **Iniciar preparo na cozinha:**
```bash
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/start
```

4. **Finalizar preparo:**
```bash
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/finish
```

5. **Despachar pedido:**
```bash
curl -X PUT http://localhost:8080/api/v1/orders/1/dispatch
```

6. **Entregar pedido:**
```bash
curl -X PUT http://localhost:8080/api/v1/orders/1/deliver
```

## 🛡️ Tratamento de Erros

A API retorna erros padronizados:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Erro de validação nos campos de entrada",
  "path": "/api/v1/customers",
  "fieldErrors": [
    {
      "field": "email",
      "rejectedValue": "email-inválido",
      "message": "Email deve ter um formato válido"
    }
  ]
}
```

## 🤝 Contribuindo

1. Fork o projeto
2. Crie uma branch (`git checkout -b feature/nova-funcionalidade`)
3. Commit suas mudanças (`git commit -am 'Adiciona nova funcionalidade'`)
4. Push para a branch (`git push origin feature/nova-funcionalidade`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 👨‍💻 Autor

Desenvolvido seguindo as melhores práticas de **Clean Code**, **SOLID** e **Design Patterns**.

---

**Status do Projeto**: ✅ Concluído - Pronto para produção