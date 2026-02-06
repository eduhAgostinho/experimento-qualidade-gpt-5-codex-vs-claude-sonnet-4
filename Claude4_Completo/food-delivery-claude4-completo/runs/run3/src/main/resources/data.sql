-- Inserir itens do menu
INSERT INTO menu_items (name, description, price, available, category, preparation_time_minutes, created_at) VALUES
('Hambúrguer Clássico', 'Hambúrguer de carne bovina com alface, tomate e queijo', 25.90, true, 'Hambúrgueres', 15, CURRENT_TIMESTAMP),
('Pizza Margherita', 'Pizza com molho de tomate, mussarela e manjericão', 35.00, true, 'Pizzas', 25, CURRENT_TIMESTAMP),
('Batata Frita', 'Porção de batatas fritas crocantes', 12.50, true, 'Acompanhamentos', 8, CURRENT_TIMESTAMP),
('Refrigerante Lata', 'Refrigerante gelado 350ml', 6.00, true, 'Bebidas', 2, CURRENT_TIMESTAMP),
('Sanduíche Natural', 'Sanduíche integral com peito de peru e salada', 18.90, true, 'Sanduíches', 10, CURRENT_TIMESTAMP);

-- Inserir modificadores para os itens do menu
INSERT INTO modifiers (name, description, price_change, available, menu_item_id, created_at) VALUES
('Extra Queijo', 'Adiciona mais queijo ao hambúrguer', 3.00, true, 1, CURRENT_TIMESTAMP),
('Sem Cebola', 'Remove a cebola do hambúrguer', 0.00, true, 1, CURRENT_TIMESTAMP),
('Bacon Extra', 'Adiciona bacon crocante', 5.00, true, 1, CURRENT_TIMESTAMP),
('Borda Recheada', 'Pizza com borda recheada de catupiry', 8.00, true, 2, CURRENT_TIMESTAMP),
('Sem Glúten', 'Massa sem glúten para a pizza', 4.00, true, 2, CURRENT_TIMESTAMP),
('Porção Grande', 'Batata frita em porção grande', 5.00, true, 3, CURRENT_TIMESTAMP);