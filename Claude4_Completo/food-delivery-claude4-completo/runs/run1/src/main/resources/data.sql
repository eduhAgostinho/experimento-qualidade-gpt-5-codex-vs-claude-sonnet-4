-- Sample data for food delivery application

-- Insert sample menu items
INSERT INTO menu_items (id, name, description, price, available, category) VALUES 
(1, 'Hambúrguer Clássico', 'Hambúrguer com carne, queijo, alface e tomate', 25.90, true, 'Lanches'),
(2, 'Pizza Margherita', 'Pizza com molho de tomate, mussarela e manjericão', 32.50, true, 'Pizzas'),
(3, 'Batata Frita', 'Porção de batata frita crocante', 15.00, true, 'Acompanhamentos'),
(4, 'Refrigerante', 'Bebida gelada 350ml', 5.50, true, 'Bebidas'),
(5, 'Sorvete', 'Sorvete de chocolate com cobertura', 12.00, true, 'Sobremesas'),
(6, 'Hambúrguer Bacon', 'Hambúrguer com bacon, queijo e molho especial', 28.90, true, 'Lanches'),
(7, 'Pizza Calabresa', 'Pizza com calabresa, cebola e azeitonas', 35.00, true, 'Pizzas'),
(8, 'Salada Caesar', 'Salada com alface, frango, croutons e molho caesar', 22.00, true, 'Saladas'),
(9, 'Suco Natural', 'Suco de laranja natural 300ml', 8.00, true, 'Bebidas'),
(10, 'Brownie', 'Brownie de chocolate com nozes', 14.50, true, 'Sobremesas');

-- Sample customers will be created through API calls