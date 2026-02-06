# Food Delivery API - Sistema de Restaurante

Uma API REST desenvolvida em Spring Boot (Java 17) que implementa um sistema completo de delivery para restaurantes, incluindo gerenciamento de clientes, pedidos, cozinha e programa de fidelidade.

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Validation**
- **H2 Database** (em memória)
- **Lombok**
- **JUnit 5**
- **Mockito**
- **Gradle**

## 📋 Funcionalidades

### 🔹 Gestão de Clientes
- Criação de novos clientes
- Consulta de clientes por ID
- Listagem paginada de clientes
- Sistema de fidelidade com três níveis: NORMAL, VIP e VIP+
- Acúmulo automático de pontos de fidelidade

### 🔹 Sistema de Pedidos
- Criação de pedidos com múltiplos itens
- Suporte a modificadores de itens (com ou sem custo adicional)
- Cálculo automático de totais, descontos e frete
- Aplicação automática de benefícios de fidelidade
- Uso de pontos de fidelidade como desconto
- Controle de status: CRIADO → SAIU_PARA_ENTREGA → ENTREGUE

### 🔹 Gestão da Cozinha
- Controle de tarefas de preparo
- Status de tarefas: NA_FILA → EM_PREPARO → PRONTO
- Estatísticas da cozinha em tempo real
- Integração com fluxo de pedidos

### 🔹 Programa de Fidelidade
- **NORMAL**: Cliente padrão
- **VIP**: 5% desconto em pedidos acima de R$30 + frete grátis (≥500 pontos)
- **VIP+**: 10% desconto + frete grátis (≥1000 pontos)
- Geração automática de pontos: 1 ponto a cada R$10 gastos

## 🏗️ Arquitetura

O projeto segue os princípios de Clean Architecture e SOLID:

```
src/main/java/com/example/food_delivery/
├── controller/          # Controllers REST
├── service/            # Lógica de negócio
├── repository/         # Acesso a dados (Spring Data JPA)
├── domain/
│   ├── entity/         # Entidades JPA
│   └── enums/          # Enumerações
├── dto/
│   ├── request/        # DTOs de entrada
│   └── response/       # DTOs de saída
├── exception/          # Exceções customizadas
└── FoodDeliveryApplication.java
```

## 🔧 Configuração e Execução

### Pré-requisitos
- Java 17+
- Gradle 7+

### Executando a aplicação

1. **Clone o repositório**
```bash
git clone <repository-url>
cd food-delivery-claude4-completo/runs/run2
```

2. **Execute a aplicação**
```bash
./gradlew bootRun
```

3. **Acesse a aplicação**
- API: http://localhost:8080
- Console H2: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:fooddeliverydb`
  - Username: `sa`
  - Password: `password`

### Executando os testes
```bash
./gradlew test
```

## 📚 API Endpoints

### 👥 Clientes

#### Criar Cliente
```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao.silva@email.com",
  "phone": "11987654321",
  "address": "Rua das Flores, 123 - São Paulo, SP"
}
```

#### Buscar Cliente
```http
GET /api/v1/customers/{id}
```

#### Listar Clientes
```http
GET /api/v1/customers?page=0&size=20
```

### 🛒 Pedidos

#### Criar Pedido
```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "deliveryType": "NORMAL",
  "loyaltyPointsToUse": 0,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "modifierIds": [1, 3]
    },
    {
      "menuItemId": 2,
      "quantity": 1,
      "modifierIds": []
    }
  ]
}
```

#### Buscar Pedido
```http
GET /api/v1/orders/{id}
```

#### Listar Pedidos
```http
GET /api/v1/orders?page=0&size=20
```

#### Despachar Pedido
```http
PUT /api/v1/orders/{id}/dispatch
```

#### Entregar Pedido
```http
PUT /api/v1/orders/{id}/deliver
```

### 🍳 Cozinha

#### Listar Tarefas da Cozinha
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

#### Estatísticas da Cozinha
```http
GET /api/v1/kitchen/statistics
```

## 🗄️ Modelo de Dados

### Principais Entidades

- **Customer**: Clientes com sistema de fidelidade
- **Order**: Pedidos com cálculos automáticos
- **OrderItem**: Itens do pedido com modificadores
- **MenuItem**: Itens do cardápio
- **Modifier**: Modificadores dos itens (ex: extra queijo)
- **KitchenJob**: Tarefas da cozinha

### Relacionamentos
- Customer 1:N Order
- Order 1:N OrderItem
- Order 1:1 KitchenJob
- OrderItem N:N Modifier
- OrderItem N:1 MenuItem

## 🧪 Testes

O projeto inclui testes unitários abrangentes:

- **Testes de Entidade**: Validação de lógica de domínio
- **Testes de Service**: Regras de negócio e integrações
- **Testes de Controller**: Endpoints REST e validações
- **Cobertura**: > 80% do código

Executar testes com relatório de cobertura:
```bash
./gradlew test jacocoTestReport
```

## 🔄 Fluxo de Pedidos

1. **Cliente cria pedido** → Status: `CRIADO`
2. **Sistema cria tarefa na cozinha** → Status: `NA_FILA`
3. **Cozinha inicia preparo** → Status: `EM_PREPARO`
4. **Cozinha finaliza preparo** → Status: `PRONTO`
5. **Pedido é despachado** → Status: `SAIU_PARA_ENTREGA`
6. **Pedido é entregue** → Status: `ENTREGUE`
   - Pagamento confirmado (se CASH)
   - Pontos de fidelidade creditados

## 💰 Regras de Negócio

### Cálculo de Totais
```
Total = (Itens + Modificadores) - Desconto - Pontos Usados + Frete
```

### Frete
- Padrão: R$ 10,00
- Grátis para clientes VIP e VIP+

### Descontos de Fidelidade
- **VIP**: 5% em pedidos acima de R$ 30,00
- **VIP+**: 10% em todos os pedidos

### Pontos de Fidelidade
- Ganho: 1 ponto a cada R$ 10,00 gastos
- Uso: 1 ponto = R$ 1,00 de desconto
- Upgrade automático de nível baseado no total de pontos

## 🚫 Validações e Restrições

- Delivery EXPRESS apenas para clientes VIP/VIP+
- Pedidos só saem para entrega quando a cozinha está pronta
- Validação de disponibilidade de itens e modificadores
- Validação de dados de entrada com Bean Validation
- Tratamento global de exceções

## 📊 Dados de Exemplo

A aplicação inicia com dados de exemplo:
- 5 clientes (diferentes níveis de fidelidade)
- 10 itens de cardápio (categorias variadas)
- 10 modificadores (com e sem custo)

## 🔍 Monitoramento

- Logs estruturados com SLF4J
- Console H2 para inspeção de dados
- Endpoints de estatísticas da cozinha

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está licenciado sob a licença MIT - veja o arquivo [LICENSE](LICENSE) para detalhes.

## 👨‍💻 Autor

Desenvolvido seguindo boas práticas de Clean Code, SOLID e arquitetura limpa.