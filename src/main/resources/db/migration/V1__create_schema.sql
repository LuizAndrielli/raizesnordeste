-- =====================================================================
-- V1__create_schema.sql
-- Criação do schema inicial do banco de dados
-- Rede Raízes do Nordeste - Projeto Multidisciplinar - Trilha Back-End
-- =====================================================================

-- ===================== USUÁRIOS =====================
CREATE TABLE usuarios (
    id              UUID PRIMARY KEY,
    nome            VARCHAR(150)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    senha_hash      VARCHAR(255)    NOT NULL,
    perfil          VARCHAR(20)     NOT NULL,
    consentimento_lgpd BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em       TIMESTAMP       NOT NULL
);

-- ===================== UNIDADES =====================
CREATE TABLE unidades (
    id              UUID PRIMARY KEY,
    nome            VARCHAR(150)    NOT NULL,
    cnpj            VARCHAR(20)     NOT NULL UNIQUE,
    endereco        VARCHAR(255)    NOT NULL,
    tipo_operacao   VARCHAR(20)     NOT NULL,
    ativa           BOOLEAN         NOT NULL DEFAULT TRUE
);

-- ===================== PRODUTOS =====================
CREATE TABLE produtos (
    id              UUID PRIMARY KEY,
    nome            VARCHAR(150)    NOT NULL,
    descricao       VARCHAR(500),
    preco           DECIMAL(10,2)   NOT NULL,
    categoria       VARCHAR(30)     NOT NULL,
    disponivel      BOOLEAN         NOT NULL DEFAULT TRUE,
    sazonal         BOOLEAN         NOT NULL DEFAULT FALSE,
    vigencia_inicio DATE,
    vigencia_fim    DATE
);

-- ===================== ESTOQUE =====================
CREATE TABLE estoque (
    id              UUID PRIMARY KEY,
    unidade_id      UUID            NOT NULL REFERENCES unidades(id),
    produto_id      UUID            NOT NULL REFERENCES produtos(id),
    quantidade      INT             NOT NULL DEFAULT 0,
    atualizado_em   TIMESTAMP       NOT NULL,
    CONSTRAINT uk_estoque_unidade_produto UNIQUE (unidade_id, produto_id)
);

-- ===================== MOVIMENTACAO_ESTOQUE =====================
CREATE TABLE movimentacao_estoque (
    id              UUID PRIMARY KEY,
    estoque_id      UUID            NOT NULL REFERENCES estoque(id),
    tipo            VARCHAR(10)     NOT NULL,
    quantidade      INT             NOT NULL,
    motivo          VARCHAR(255),
    criado_em       TIMESTAMP       NOT NULL
);

-- ===================== PEDIDOS =====================
CREATE TABLE pedidos (
    id              UUID PRIMARY KEY,
    cliente_id      UUID            REFERENCES usuarios(id),
    unidade_id      UUID            NOT NULL REFERENCES unidades(id),
    canal_pedido    VARCHAR(20)     NOT NULL,
    status          VARCHAR(30)     NOT NULL,
    total           DECIMAL(10,2)   NOT NULL DEFAULT 0,
    forma_pagamento VARCHAR(20)     NOT NULL,
    criado_em       TIMESTAMP       NOT NULL,
    atualizado_em   TIMESTAMP       NOT NULL
);

-- ===================== ITENS_PEDIDO =====================
CREATE TABLE itens_pedido (
    id              UUID PRIMARY KEY,
    pedido_id       UUID            NOT NULL REFERENCES pedidos(id),
    produto_id      UUID            NOT NULL REFERENCES produtos(id),
    quantidade      INT             NOT NULL,
    preco_unitario  DECIMAL(10,2)   NOT NULL
);

-- ===================== PAGAMENTOS =====================
CREATE TABLE pagamentos (
    id                  UUID PRIMARY KEY,
    pedido_id           UUID            NOT NULL UNIQUE REFERENCES pedidos(id),
    valor               DECIMAL(10,2)   NOT NULL,
    status              VARCHAR(20)     NOT NULL,
    gateway_response    VARCHAR(1000),
    transaction_id      VARCHAR(100),
    processado_em       TIMESTAMP
);

-- ===================== FIDELIDADE =====================
CREATE TABLE fidelidade (
    id              UUID PRIMARY KEY,
    cliente_id      UUID            NOT NULL UNIQUE REFERENCES usuarios(id),
    pontos_saldo    INT             NOT NULL DEFAULT 0,
    atualizado_em   TIMESTAMP       NOT NULL
);

-- ===================== HISTORICO_FIDELIDADE =====================
CREATE TABLE historico_fidelidade (
    id              UUID PRIMARY KEY,
    fidelidade_id   UUID            NOT NULL REFERENCES fidelidade(id),
    pedido_id       UUID            REFERENCES pedidos(id),
    pontos          INT             NOT NULL,
    tipo            VARCHAR(10)     NOT NULL,
    criado_em       TIMESTAMP       NOT NULL
);

-- ===================== AUDIT_LOG =====================
CREATE TABLE audit_log (
    id              UUID PRIMARY KEY,
    usuario_id      UUID            REFERENCES usuarios(id),
    acao            VARCHAR(100)    NOT NULL,
    entidade        VARCHAR(100)    NOT NULL,
    entidade_id     UUID,
    payload         VARCHAR(2000),
    criado_em       TIMESTAMP       NOT NULL
);

-- ===================== ÍNDICES =====================
CREATE INDEX idx_pedidos_canal ON pedidos(canal_pedido);
CREATE INDEX idx_pedidos_status ON pedidos(status);
CREATE INDEX idx_pedidos_unidade ON pedidos(unidade_id);
CREATE INDEX idx_estoque_unidade ON estoque(unidade_id);
CREATE INDEX idx_audit_log_entidade ON audit_log(entidade, entidade_id);
