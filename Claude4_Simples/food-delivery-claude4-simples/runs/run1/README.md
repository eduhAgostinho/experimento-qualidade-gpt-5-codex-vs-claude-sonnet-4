# Food Delivery API

API REST desenvolvida em Spring Boot para gerenciamento de pedidos em uma rede de restaurantes.

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Validation**
- **H2 Database** (em memória para desenvolvimento)
- **Lombok**
- **Gradle**

## 📋 Funcionalidades

### Sistema de Clientes
- ✅ Cadastro de clientes com diferentes níveis (REGULAR, VIP, VIP+)
- ✅ Sistema de pontos de fidelidade
- ✅ Descontos automáticos para clientes VIP/VIP+

### Sistema de Pedidos
- ✅ Criação de pedidos com múltiplos itens
- ✅ Modificadores de itens (com ou sem custo adicional)
- ✅ Cálculo automático de valores (subtotal, desconto, frete, total)
- ✅ Tipos de entrega (NORMAL e EXPRESS - apenas para VIP/VIP+)
- ✅ Estados do pedido: `CRIADO` → `SAIU_PARA_ENTREGA` → `ENTREGUE`

### Sistema de Cozinha
- ✅ Gerenciamento de tarefas da cozinha
- ✅ Estados das tarefas: `NA_FILA` → `EM_PREPARO` → `PRONTO`
- ✅ Integração com o sistema de pedidos

### Regras de Negócio
- ✅ Frete fixo de R$ 10,00 (grátis para VIP/VIP+)
- ✅ Desconto VIP: 5% em pedidos acima de R$ 30,00
- ✅ Desconto VIP+: 10% em pedidos acima de R$ 30,00
- ✅ Pontos de fidelidade: 1 ponto a cada R$ 10,00 gastos
- ✅ Uso de pontos como desconto (1 ponto = R$ 1,00)
- ✅ Confirmação de pagamento automática na entrega

## 📦 Como Executar

### Pré-requisitos
- Java 17 ou superior
- Gradle 7.x ou superior

### Passos para Execução

1. **Clone o repositório**
   ```bash
   git clone <repository-url>
   cd food-delivery
   ```

2. **Execute a aplicação**
   ```bash
   ./gradlew bootRun
   ```

3. **Acesse a aplicação**
   - API: `http://localhost:8080`
   - Console H2: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:fooddelivery`
     - Username: `sa`
     - Password: `password`

## 🔄 Configuração de Banco de Dados

### H2 (Desenvolvimento - Padrão)
```properties
spring.datasource.url=jdbc:h2:mem:fooddelivery
spring.datasource.username=sa
spring.datasource.password=password
```

### PostgreSQL (Produção)
Para usar PostgreSQL, ative o perfil `prod`:
```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```

E configure as variáveis no `application-prod.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fooddelivery
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## 📚 Endpoints da API

### 👥 Clientes

#### Criar Cliente
```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao.silva@email.com", 
  "phone": "11987654321",
  "address": "Rua das Flores, 123",
  "tier": "REGULAR"
}
```

#### Buscar Cliente por ID
```http
GET /api/v1/customers/{id}
```

#### Listar Todos os Clientes
```http
GET /api/v1/customers
```

### 🛒 Pedidos

#### Criar Pedido
```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "loyaltyPointsUsed": 0,
  "items": [
    {
      "itemName": "Hambúrguer Artesanal",
      "basePrice": 25.00,
      "quantity": 1,
      "modifiers": [
        {
          "name": "Extra Queijo",
          "price": 2.00
        },
        {
          "name": "Sem Cebola", 
          "price": 0.00
        }
      ]
    }
  ]
}
```

#### Buscar Pedido por ID
```http
GET /api/v1/orders/{id}
```

#### Listar Todos os Pedidos
```http
GET /api/v1/orders
```

#### Despachar Pedido (CRIADO → SAIU_PARA_ENTREGA)
```http
PUT /api/v1/orders/{id}/dispatch
```

#### Entregar Pedido (SAIU_PARA_ENTREGA → ENTREGUE)
```http
PUT /api/v1/orders/{id}/deliver
```

### 👨‍🍳 Cozinha

#### Listar Tarefas da Cozinha
```http
GET /api/v1/kitchen/jobs
```

#### Filtrar Tarefas por Status
```http
GET /api/v1/kitchen/jobs?status=NA_FILA
```

#### Iniciar Preparo (NA_FILA → EM_PREPARO)
```http
PUT /api/v1/kitchen/jobs/{id}/start
```

#### Finalizar Preparo (EM_PREPARO → PRONTO)
```http
PUT /api/v1/kitchen/jobs/{id}/finish
```

## 📊 Exemplos de Fluxo Completo

### Fluxo 1: Pedido Cliente Regular
1. Criar cliente regular
2. Criar pedido de R$ 25,00
3. Total: R$ 25,00 + R$ 10,00 (frete) = R$ 35,00
4. Iniciar preparo na cozinha
5. Finalizar preparo na cozinha
6. Despachar pedido
7. Entregar pedido → Cliente ganha 3 pontos de fidelidade

### Fluxo 2: Pedido Cliente VIP
1. Criar cliente VIP
2. Criar pedido de R$ 40,00
3. Desconto VIP: 5% = R$ 2,00
4. Frete: R$ 0,00 (grátis para VIP)
5. Total: R$ 40,00 - R$ 2,00 = R$ 38,00
6. Seguir fluxo da cozinha e entrega
7. Cliente ganha 3 pontos de fidelidade

## 🏗️ Arquitetura do Projeto

```
src/main/java/com/example/food_delivery/
├── controller/          # Controllers REST
├── dto/                # DTOs de request/response
│   ├── request/
│   └── response/
├── entity/             # Entidades JPA
├── enums/              # Enumerações
├── mapper/             # Mapeamento entre DTOs e entidades
├── repository/         # Interfaces de repositório
└── service/            # Regras de negócio
```

## 🧪 Dados de Teste

A aplicação carrega automaticamente dados de exemplo:

- **Cliente Regular**: joao.silva@email.com
- **Cliente VIP**: maria.santos@email.com (50 pontos)
- **Cliente VIP+**: pedro.oliveira@email.com (100 pontos)

## ⚙️ Validações Implementadas

### Cliente
- Nome obrigatório
- Email obrigatório e válido
- Telefone obrigatório (10-11 dígitos)
- Endereço obrigatório

### Pedido
- ID do cliente obrigatório
- Lista de itens não pode estar vazia
- Pontos de fidelidade não podem exceder o saldo do cliente
- Entrega EXPRESS apenas para VIP/VIP+

### Item do Pedido
- Nome do item obrigatório
- Preço base obrigatório e positivo
- Quantidade obrigatória e positiva

## 🚨 Tratamento de Erros

A API implementa tratamento global de exceções:

- **400 Bad Request**: Dados inválidos ou regras de negócio violadas
- **404 Not Found**: Recurso não encontrado
- **500 Internal Server Error**: Erros internos do servidor

Exemplo de resposta de erro:
```json
{
  "status": 400,
  "message": "Cliente com este email já existe",
  "timestamp": "2025-09-30T10:30:00"
}
```

## 🔧 Configurações Avançadas

### Profiles
- `default`: H2 em memória
- `prod`: PostgreSQL (configurar credenciais)

### Logs
Para habilitar logs SQL detalhados:
```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

## 📝 Próximas Melhorias

- [ ] Autenticação e autorização
- [ ] Paginação nos endpoints de listagem
- [ ] Cache Redis para consultas frequentes
- [ ] Métricas e monitoramento
- [ ] Testes unitários e de integração
- [ ] Docker e Docker Compose
- [ ] Documentação OpenAPI/Swagger

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.