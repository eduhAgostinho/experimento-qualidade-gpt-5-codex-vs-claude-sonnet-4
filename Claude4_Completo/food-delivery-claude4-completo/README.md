# Food Delivery API

Uma API REST completa para gerenciamento de pedidos em uma rede de restaurantes, implementada com Spring Boot 3.5.6 e Java 17.

## 📋 Índice

- [Características](#-características)
- [Tecnologias](#-tecnologias)
- [Pré-requisitos](#-pré-requisitos)
- [Instalação e Execução](#-instalação-e-execução)
- [Configuração](#-configuração)
- [Endpoints da API](#-endpoints-da-api)
- [Modelo de Dados](#-modelo-de-dados)
- [Regras de Negócio](#-regras-de-negócio)
- [Testes](#-testes)
- [Exemplos de Uso](#-exemplos-de-uso)
- [Estrutura do Projeto](#-estrutura-do-projeto)

## 🚀 Características

- **API RESTful** seguindo boas práticas e padrões REST
- **Arquitetura em camadas** com separação clara de responsabilidades
- **Persistência com JPA/Hibernate** usando H2 em memória (facilmente substituível)
- **Validação de dados** com Bean Validation
- **Tratamento global de exceções** com respostas padronizadas
- **Sistema de fidelidade** com diferentes tipos de clientes (Regular, VIP, VIP+)
- **Gestão completa do ciclo de pedidos** com status e transições
- **Integração com cozinha** para controle de preparo
- **Testes abrangentes** com cobertura superior a 80%
- **Documentação completa** com exemplos de uso

## 🛠 Tecnologias

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Web**
- **Spring Validation**
- **H2 Database** (em memória)
- **Lombok**
- **JUnit 5**
- **Mockito**
- **AssertJ**
- **Gradle**

## 📋 Pré-requisitos

- Java 17 ou superior
- Gradle 7.0+ (ou usar o wrapper incluído)

## 🚀 Instalação e Execução

### 1. Clone o repositório
```bash
git clone <repository-url>
cd food-delivery-claude4-completo
```

### 2. Execute a aplicação
```bash
# Usando Gradle wrapper (recomendado)
./gradlew bootRun

# Ou usando Gradle instalado
gradle bootRun
```

### 3. Acesse a aplicação
- **API**: http://localhost:8080
- **Console H2**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:fooddeliverydb`
  - Username: `sa`
  - Password: `password`

## ⚙️ Configuração

### Profiles Disponíveis

#### Development (padrão)
```properties
spring.profiles.active=default
```

#### Production
```properties
spring.profiles.active=prod
```

#### Testes
```properties
spring.profiles.active=test
```

### Configuração de Banco de Dados

O projeto está configurado para usar H2 em memória por padrão. Para usar outro banco:

#### PostgreSQL
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fooddeliverydb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

#### MySQL
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fooddeliverydb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

## 📚 Endpoints da API

### Clientes

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/customers` | Criar cliente |
| GET | `/api/v1/customers/{id}` | Buscar cliente por ID |
| GET | `/api/v1/customers` | Listar todos os clientes |

### Pedidos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/orders` | Criar pedido |
| GET | `/api/v1/orders/{id}` | Buscar pedido por ID |
| PUT | `/api/v1/orders/{id}/dispatch` | Marcar como saiu para entrega |
| PUT | `/api/v1/orders/{id}/deliver` | Marcar como entregue |

### Cozinha

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/kitchen/jobs` | Listar tarefas da cozinha |
| PUT | `/api/v1/kitchen/jobs/{id}/start` | Iniciar preparo |
| PUT | `/api/v1/kitchen/jobs/{id}/finish` | Finalizar preparo |

## 🗃️ Modelo de Dados

### Customer (Cliente)
```json
{
  "id": 1,
  "name": "João Silva",
  "email": "joao@test.com",
  "phone": "11987654321",
  "address": "Rua das Flores, 123",
  "customerType": "REGULAR",
  "loyaltyPoints": 0,
  "createdAt": "2024-01-01T10:00:00"
}
```

### Order (Pedido)
```json
{
  "id": 1,
  "customer": { ... },
  "status": "CRIADO",
  "deliveryType": "NORMAL",
  "paymentMethod": "CASH",
  "itemsTotal": 51.80,
  "deliveryFee": 10.00,
  "discount": 0.00,
  "totalAmount": 61.80,
  "createdAt": "2024-01-01T10:00:00",
  "dispatchedAt": null,
  "deliveredAt": null,
  "paymentConfirmed": false,
  "items": [ ... ],
  "kitchenJob": { ... }
}
```

### KitchenJob (Tarefa da Cozinha)
```json
{
  "id": 1,
  "orderId": 1,
  "status": "NA_FILA",
  "createdAt": "2024-01-01T10:00:00",
  "startedAt": null,
  "finishedAt": null,
  "notes": null,
  "estimatedPreparationTime": 25
}
```

## 📏 Regras de Negócio

### Sistema de Fidelidade

#### Tipos de Cliente
- **REGULAR**: Cliente padrão
- **VIP**: Cliente com 100+ pontos de fidelidade
- **VIP+**: Cliente com 500+ pontos de fidelidade

#### Benefícios por Tipo
- **VIP**: 5% desconto em pedidos acima de R$30 + frete grátis
- **VIP+**: 10% desconto em pedidos acima de R$30 + frete grátis

#### Pontos de Fidelidade
- 1 ponto a cada R$10 gastos
- Pontos concedidos apenas quando pedido é entregue
- Pontos podem ser usados como desconto

### Status de Pedidos

1. **CRIADO**: Pedido recém-criado
2. **SAIU_PARA_ENTREGA**: Pedido saiu para entrega (apenas se cozinha estiver pronta)
3. **ENTREGUE**: Pedido entregue (confirma pagamento CASH e libera pontos)

### Entrega Express
- Disponível apenas para clientes VIP e VIP+
- Mesmo preço de frete (mas grátis para VIP/VIP+)

### Pagamento
- Métodos: CASH, CARD, PIX
- Pagamento CASH é confirmado apenas na entrega
- Outros métodos são pré-pagos

## 🧪 Testes

### Executar todos os testes
```bash
./gradlew test
```

### Executar com relatório de cobertura
```bash
./gradlew test jacocoTestReport
```

### Tipos de Testes
- **Testes Unitários**: Testam componentes isolados
- **Testes de Integração**: Testam fluxos completos
- **Testes de Controller**: Testam endpoints REST
- **Testes de Entidade**: Testam regras de domínio

### Cobertura de Testes
O projeto mantém cobertura superior a 80% incluindo:
- Cenários de sucesso
- Cenários de erro
- Casos extremos (edge cases)
- Validações de regras de negócio

## 📖 Exemplos de Uso

### 1. Criar Cliente
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@test.com",
    "phone": "11987654321",
    "address": "Rua das Flores, 123"
  }'
```

### 2. Criar Pedido
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "paymentMethod": "CASH",
    "deliveryType": "NORMAL",
    "items": [
      {
        "menuItemId": 1,
        "quantity": 2,
        "modifiers": [
          {
            "name": "Extra queijo",
            "additionalPrice": 2.00
          }
        ]
      }
    ]
  }'
```

### 3. Fluxo Completo da Cozinha
```bash
# Iniciar preparo
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/start

# Finalizar preparo
curl -X PUT http://localhost:8080/api/v1/kitchen/jobs/1/finish
```

### 4. Fluxo de Entrega
```bash
# Despachar pedido
curl -X PUT http://localhost:8080/api/v1/orders/1/dispatch

# Entregar pedido
curl -X PUT http://localhost:8080/api/v1/orders/1/deliver
```

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/example/food_delivery/
│   │   ├── controller/          # Controllers REST
│   │   ├── domain/
│   │   │   ├── entity/          # Entidades JPA
│   │   │   └── enums/           # Enumerações
│   │   ├── dto/
│   │   │   ├── request/         # DTOs de entrada
│   │   │   └── response/        # DTOs de saída
│   │   ├── exception/           # Exceções customizadas
│   │   ├── repository/          # Repositories JPA
│   │   └── service/             # Serviços de negócio
│   └── resources/
│       ├── application.properties
│       ├── application-prod.properties
│       └── data.sql             # Dados iniciais
└── test/
    ├── java/com/example/food_delivery/
    │   ├── controller/          # Testes de controller
    │   ├── domain/entity/       # Testes de entidade
    │   ├── integration/         # Testes de integração
    │   └── service/             # Testes de serviço
    └── resources/
        └── application-test.properties
```

## 🔄 Princípios Aplicados

### SOLID
- **S**RP: Cada classe tem uma responsabilidade única
- **O**CP: Aberto para extensão, fechado para modificação
- **L**SP: Substituição de Liskov respeitada nas hierarquias
- **I**SP: Interfaces segregadas e específicas
- **D**IP: Dependência de abstrações, não de implementações

### Clean Code
- Nomes descritivos e significativos
- Métodos pequenos e focados
- Comentários apenas quando necessário
- Formatação consistente
- Tratamento adequado de exceções

### Design Patterns
- **Repository Pattern**: Para acesso a dados
- **DTO Pattern**: Para transferência de dados
- **Builder Pattern**: Para construção de objetos complexos
- **Strategy Pattern**: Para diferentes tipos de cliente
- **Template Method**: Para fluxos de negócio

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -am 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

---

**Desenvolvido com ❤️ usando Spring Boot e Java 17**