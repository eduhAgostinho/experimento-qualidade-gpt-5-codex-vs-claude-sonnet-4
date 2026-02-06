-- Insert initial menu items
INSERT INTO menu_items (name, description, price, category, available, created_at, updated_at) VALUES 
('Hambúrguer Clássico', 'Hambúrguer com carne, alface, tomate e molho especial', 25.90, 'Hambúrgueres', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Cheeseburger', 'Hambúrguer com queijo, carne, alface, tomate e molho especial', 28.90, 'Hambúrgueres', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Hambúrguer Bacon', 'Hambúrguer com bacon, carne, alface, tomate e molho especial', 32.90, 'Hambúrgueres', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pizza Margherita', 'Pizza com molho de tomate, mussarela e manjericão', 35.90, 'Pizzas', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pizza Pepperoni', 'Pizza com molho de tomate, mussarela e pepperoni', 42.90, 'Pizzas', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Refrigerante Lata', 'Refrigerante gelado em lata 350ml', 4.50, 'Bebidas', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Suco Natural', 'Suco natural de frutas 500ml', 8.90, 'Bebidas', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Batata Frita', 'Porção de batata frita crocante', 12.90, 'Acompanhamentos', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Onion Rings', 'Anéis de cebola empanados e fritos', 15.90, 'Acompanhamentos', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Salada Caesar', 'Salada com alface, croutons, parmesão e molho caesar', 22.90, 'Saladas', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert modifiers
INSERT INTO modifiers (name, description, price_change, available, created_at, updated_at) VALUES 
('Extra Queijo', 'Porção adicional de queijo', 2.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Extra Bacon', 'Porção adicional de bacon', 3.50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Sem Cebola', 'Retirar cebola do produto', 0.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Sem Tomate', 'Retirar tomate do produto', 0.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Extra Molho', 'Porção adicional de molho especial', 1.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pão Integral', 'Substituir pão normal por integral', 1.50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Bem Passado', 'Carne bem passada', 0.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Mal Passado', 'Carne mal passada', 0.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Extra Alface', 'Porção adicional de alface', 1.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Molho Picante', 'Adicionar molho picante', 0.50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample customers
INSERT INTO customers (name, email, phone, address, loyalty_tier, loyalty_points, created_at, updated_at) VALUES 
('João Silva', 'joao.silva@email.com', '11987654321', 'Rua das Flores, 123 - São Paulo, SP', 'NORMAL', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Maria Santos', 'maria.santos@email.com', '11987654322', 'Av. Paulista, 456 - São Paulo, SP', 'VIP', 750, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pedro Oliveira', 'pedro.oliveira@email.com', '11987654323', 'Rua Augusta, 789 - São Paulo, SP', 'VIP_PLUS', 1250, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Ana Costa', 'ana.costa@email.com', '11987654324', 'Rua Oscar Freire, 321 - São Paulo, SP', 'NORMAL', 150, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Carlos Ferreira', 'carlos.ferreira@email.com', '11987654325', 'Rua da Consolação, 654 - São Paulo, SP', 'VIP', 980, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);