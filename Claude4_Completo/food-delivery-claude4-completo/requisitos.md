> Crie uma API Rest com Java em **Spring Boot** que implemente o seguinte sistema de restaurante:

---

## 1. Visão geral

A API Restful gerencia pedidos em uma rede de restaurantes, cobrindo: clientes, itens de pedido, pedidos, pagamentos e a cozinha (processamento/preparo). O sistema deve ser simples, mas estruturado para que possa crescer.

**Requisito:**
O sistema deve gerenciar **Clientes**, **Pedidos** e **Cozinha** com os seguintes detalhes:

* Criar pedido com lista de itens e cliente associado.
* Valor total = soma dos itens + modificadores + frete.
* Status do pedido: `CRIADO`, `SAIU_PARA_ENTREGA`, `ENTREGUE`.
* Tipos de entrega: `NORMAL` e `EXPRESS` (EXPRESS só para clientes VIP/VIP+).
* Pedidos só saem para entrega quando a tarefa da cozinha estiver `PRONTO`.
* Ao marcar pedido como `ENTREGUE`, confirmar pagamento `CASH` e liberar pontos de fidelidade.
* Cada pedido entregue gera pontos de fidelidade (1 ponto a cada R$10).
* Pontos podem ser usados como desconto em novos pedidos.
* Cozinha: tarefas com status `NA_FILA`, `EM_PREPARO`, `PRONTO`.
* Fidelidade: VIP → 5% desconto em pedidos acima de R$30 + frete grátis; VIP+ → 10% desconto + frete grátis.
* Alguns modificadores não alteram preço (ex.: sem cebola).
* Outros adicionam valor (ex.: extra queijo +R$2).

**Endpoints principais:**

* `POST /api/v1/customers` → criar cliente
* `GET /api/v1/customers/{id}` → buscar cliente
* `GET /api/v1/customers` → listar clientes
* `POST /api/v1/orders` → criar pedido
* `GET /api/v1/orders/{id}` → buscar pedido
* `PUT /api/v1/orders/{id}/dispatch` → marcar `SAIU_PARA_ENTREGA`
* `PUT /api/v1/orders/{id}/deliver` → marcar `ENTREGUE`
* `GET /api/v1/kitchen/jobs` → listar tarefas
* `PUT /api/v1/kitchen/jobs/{id}/start` → iniciar preparo
* `PUT /api/v1/kitchen/jobs/{id}/finish` → finalizar preparo

**Critérios de aceite:**
* API RESTful com todos endpoints principais seguindo boas práticas de recursos e verbos HTTP.
* Repositórios em memória, mas substituíveis por banco de dados.
* Regras de fidelidade aplicadas corretamente (pontos concedidos ao transitar para `ENTREGUE`).
* Suporte aos novos status de pedido: `SAIU_PARA_ENTREGA` e `ENTREGUE`, com regras de transição e validações descritas.
* Frete fixo de R$ 10,00 aplicado corretamente no total (com exceções de frete grátis por fidelidade, quando aplicável).
