-- Dados de exemplo para testar a aplicação

-- Inserir clientes de exemplo
INSERT INTO customers (name, email, phone, address, tier, loyalty_points, created_at) VALUES
('João Silva', 'joao.silva@email.com', '11987654321', 'Rua das Flores, 123', 'REGULAR', 0, CURRENT_TIMESTAMP),
('Maria Santos', 'maria.santos@email.com', '11876543210', 'Av. Paulista, 456', 'VIP', 50, CURRENT_TIMESTAMP),
('Pedro Oliveira', 'pedro.oliveira@email.com', '11765432109', 'Rua Augusta, 789', 'VIP_PLUS', 100, CURRENT_TIMESTAMP);