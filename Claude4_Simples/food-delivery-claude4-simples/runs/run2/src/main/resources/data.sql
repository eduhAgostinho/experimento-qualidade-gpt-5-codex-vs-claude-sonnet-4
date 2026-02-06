-- Inserir itens do menu
INSERT INTO menu_items (name, description, price, category, available) VALUES
('Pizza Margherita', 'Pizza tradicional com molho de tomate, queijo mussarela e manjericão', 32.90, 'Pizza', true),
('Pizza Calabresa', 'Pizza com molho de tomate, queijo mussarela e calabresa', 35.90, 'Pizza', true),
('Hambúrguer Clássico', 'Hambúrguer com carne bovina, alface, tomate e maionese', 18.50, 'Hambúrguer', true),
('Hambúrguer Bacon', 'Hambúrguer com carne bovina, bacon, queijo e molho especial', 22.90, 'Hambúrguer', true),
('Salada Caesar', 'Salada com alface romana, croutons, parmesão e molho caesar', 16.90, 'Salada', true),
('Refrigerante Lata', 'Refrigerante diversos sabores 350ml', 4.50, 'Bebida', true),
('Água Mineral', 'Água mineral sem gás 500ml', 3.00, 'Bebida', true);

-- Inserir modificadores
INSERT INTO item_modifiers (name, description, price_change, available) VALUES
('Extra Queijo', 'Porção adicional de queijo', 2.00, true),
('Extra Bacon', 'Porção adicional de bacon', 3.50, true),
('Sem Cebola', 'Remover cebola do item', 0.00, true),
('Sem Tomate', 'Remover tomate do item', 0.00, true),
('Molho Picante', 'Adicionar molho picante', 0.50, true),
('Batata Frita Extra', 'Porção adicional de batata frita', 4.00, true),
('Bordas Recheadas', 'Bordas da pizza recheadas com catupiry', 5.00, true);

-- Inserir clientes de exemplo
INSERT INTO customers (name, email, phone, address, customer_type, loyalty_points, created_at, updated_at) VALUES
('João Silva', 'joao.silva@email.com', '11987654321', 'Rua das Flores, 123 - São Paulo, SP', 'REGULAR', 25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Maria Santos', 'maria.santos@email.com', '11987654322', 'Avenida Brasil, 456 - São Paulo, SP', 'VIP', 150, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pedro Oliveira', 'pedro.oliveira@email.com', '11987654323', 'Rua dos Pinheiros, 789 - São Paulo, SP', 'VIP_PLUS', 300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Ana Costa', 'ana.costa@email.com', '11987654324', 'Alameda Santos, 321 - São Paulo, SP', 'REGULAR', 50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);