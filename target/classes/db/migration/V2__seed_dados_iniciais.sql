-- ============================================================
-- V2__seed_dados_iniciais.sql
-- Dados iniciais para testes e demonstração do MVP
-- Senha padrão de todos os usuários: Senha@123
-- Hash BCrypt gerado com fator 10
-- ============================================================

-- USUÁRIOS (senha: Senha@123)
INSERT INTO usuarios (id, nome, email, senha_hash, perfil, consentimento_lgpd, criado_em) VALUES
                                                                                              ('00000000-0000-0000-0000-000000000001', 'Admin Sistema',  'admin@raizes.com',     '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN',     TRUE,  CURRENT_TIMESTAMP),
                                                                                              ('00000000-0000-0000-0000-000000000002', 'Gerente Recife', 'gerente@raizes.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'GERENTE',   TRUE,  CURRENT_TIMESTAMP),
                                                                                              ('00000000-0000-0000-0000-000000000003', 'Ana Atendente',  'atendente@raizes.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ATENDENTE', FALSE, CURRENT_TIMESTAMP),
                                                                                              ('00000000-0000-0000-0000-000000000004', 'Joao Cozinha',   'cozinha@raizes.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'COZINHA',   FALSE, CURRENT_TIMESTAMP),
                                                                                              ('00000000-0000-0000-0000-000000000005', 'Maria Cliente',  'cliente@raizes.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'CLIENTE',   TRUE,  CURRENT_TIMESTAMP);

-- UNIDADES
INSERT INTO unidades (id, nome, cnpj, endereco, tipo_operacao, ativa) VALUES
                                                                          ('10000000-0000-0000-0000-000000000001', 'Raizes do Nordeste Matriz Recife',    '12.345.678/0001-90', 'Rua do Bom Jesus 123 Recife PE',      'COMPLETA', TRUE),
                                                                          ('10000000-0000-0000-0000-000000000002', 'Raizes do Nordeste Fortaleza Centro', '12.345.678/0002-71', 'Av Monsenhor Tabosa 500 Fortaleza CE', 'COMPLETA', TRUE),
                                                                          ('10000000-0000-0000-0000-000000000003', 'Raizes do Nordeste Salvador Barra',   '12.345.678/0003-52', 'Av Oceanica 200 Salvador BA',          'REDUZIDA', TRUE);

-- PRODUTOS
INSERT INTO produtos (id, nome, descricao, preco, categoria, disponivel, sazonal, vigencia_inicio, vigencia_fim) VALUES
                                                                                                                     ('20000000-0000-0000-0000-000000000001', 'Tapioca Tradicional',     'Tapioca de coco com manteiga de garrafa', 12.90, 'TAPIOCA',       TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000002', 'Tapioca Recheada Frango', 'Tapioca com frango desfiado e catupiry',  18.90, 'TAPIOCA',       TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000003', 'Cuscuz Nordestino',       'Cuscuz com ovos mexidos e queijo coalho', 14.50, 'CUSCUZ',        TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000004', 'Bolo de Macaxeira',       'Bolo umido de macaxeira ralada',           9.90, 'BOLO',          TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000005', 'Suco de Caja',            'Suco natural de caja da regiao',           8.00, 'SUCO',          TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000006', 'Cafe com Leite Regional', 'Cafe coado com leite e rapadura',          7.00, 'CAFE_DA_MANHA', TRUE, FALSE, NULL, NULL),
                                                                                                                     ('20000000-0000-0000-0000-000000000007', 'Arroz Doce Junino',       'Arroz doce tradicional de festa junina',   6.50, 'SOBREMESA',     TRUE, TRUE,  '2026-06-01', '2026-06-30'),
                                                                                                                     ('20000000-0000-0000-0000-000000000008', 'Pacoca de Pilao',         'Pacoca artesanal de amendoim pilado',      4.50, 'SOBREMESA',     TRUE, TRUE,  '2026-06-01', '2026-06-30');

-- ESTOQUE — Unidade Matriz Recife
INSERT INTO estoque (id, unidade_id, produto_id, quantidade, atualizado_em) VALUES
                                                                                ('30000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 50, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000002', 30, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000003', 40, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000004', 25, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000005', 60, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000006', 80, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000007', 20, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000008', 35, CURRENT_TIMESTAMP);

-- ESTOQUE — Unidade Fortaleza
INSERT INTO estoque (id, unidade_id, produto_id, quantidade, atualizado_em) VALUES
                                                                                ('30000000-0000-0000-0000-000000000011', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001', 30, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000012', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000003', 20, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000013', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000005', 15, CURRENT_TIMESTAMP),
                                                                                ('30000000-0000-0000-0000-000000000014', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000006', 40, CURRENT_TIMESTAMP);

-- FIDELIDADE — cliente seed
INSERT INTO fidelidade (id, cliente_id, pontos_saldo, atualizado_em) VALUES
    ('40000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000005', 150, CURRENT_TIMESTAMP);