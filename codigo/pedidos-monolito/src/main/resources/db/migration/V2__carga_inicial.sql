-- Catálogo inicial de produtos regionais
INSERT INTO produto (id, sku, nome, unidade, preco, ativo, versao) VALUES
 ('0f8c2c9e-6c55-4b7e-9d0a-1b8f6e2a0001', 'ACAI-POLPA-1KG', 'Polpa de açaí tipo médio 1 kg', 'UN', 28.90, TRUE, 0),
 ('0f8c2c9e-6c55-4b7e-9d0a-1b8f6e2a0002', 'CUPUACU-POLPA-1KG', 'Polpa de cupuaçu 1 kg', 'UN', 24.50, TRUE, 0),
 ('0f8c2c9e-6c55-4b7e-9d0a-1b8f6e2a0003', 'FARINHA-UARINI-1KG', 'Farinha de Uarini 1 kg', 'UN', 19.90, TRUE, 0),
 ('0f8c2c9e-6c55-4b7e-9d0a-1b8f6e2a0004', 'CASTANHA-500G', 'Castanha-da-amazônia 500 g', 'UN', 32.00, TRUE, 0),
 ('0f8c2c9e-6c55-4b7e-9d0a-1b8f6e2a0005', 'TUCUMA-KG', 'Tucumã em polpa (kg)', 'KG', 35.00, TRUE, 0);

INSERT INTO item_estoque (sku, disponivel, reservado, versao) VALUES
 ('ACAI-POLPA-1KG', 500, 0, 0),
 ('CUPUACU-POLPA-1KG', 300, 0, 0),
 ('FARINHA-UARINI-1KG', 800, 0, 0),
 ('CASTANHA-500G', 200, 0, 0),
 ('TUCUMA-KG', 120, 0, 0);
