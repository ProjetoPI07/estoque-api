INSERT INTO peca
(nome, valor, descricao, limite_estoque, item_ativo) VALUES
('Broca 2x20', 15.90, 'Broca para teste', 10, true);

INSERT INTO peca
(nome, valor, descricao, limite_estoque, item_ativo) VALUES
('Broca 4x10', 20.50, 'Broca para teste', 10, true),
('Cortador sem fio de Melancia Verde', 30.00, 'Cortador afiado', 50, true);

INSERT INTO funcionario (nome, cpf, email, telefone, regiao, cargo, senha, ativo) VALUES (
'Davi', '000.000.000-00', 'davi@construmoveis.com', '11987654321', 'Centro','Administrador','$2a$10$U0CbQR2XbNnfsWey2x7tqOYdAfDvRNsHNIIr5IlfsAx1qXj.soCMW',TRUE);