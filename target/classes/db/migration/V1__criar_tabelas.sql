-- ============================================================
-- V1__criar_tabelas.sql
-- Migration inicial: cria todas as tabelas do sistema
-- Raízes do Nordeste — Projeto Multidisciplinar UNINTER
-- Compatível com H2 2.x (sem MODE=PostgreSQL)
-- ============================================================

CREATE TABLE usuarios (
                          id                 UUID         NOT NULL,
                          nome               VARCHAR(150) NOT NULL,
                          email              VARCHAR(150) NOT NULL,
                          senha_hash         VARCHAR(255) NOT NULL,
                          perfil             VARCHAR(20)  NOT NULL,
                          consentimento_lgpd BOOLEAN      NOT NULL DEFAULT FALSE,
                          criado_em          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT pk_usuarios   PRIMARY KEY (id),
                          CONSTRAINT uq_usuarios_email UNIQUE (email),
                          CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ADMIN','GERENTE','ATENDENTE','COZINHA','CLIENTE'))
);

CREATE TABLE unidades (
                          id              UUID         NOT NULL,
                          nome            VARCHAR(150) NOT NULL,
                          cnpj            VARCHAR(18)  NOT NULL,
                          endereco        VARCHAR(300) NOT NULL,
                          tipo_operacao   VARCHAR(20)  NOT NULL,
                          ativa           BOOLEAN      NOT NULL DEFAULT TRUE,
                          CONSTRAINT pk_unidades       PRIMARY KEY (id),
                          CONSTRAINT uq_unidades_cnpj  UNIQUE (cnpj),
                          CONSTRAINT ck_unidades_tipo  CHECK (tipo_operacao IN ('COMPLETA','REDUZIDA'))
);

CREATE TABLE produtos (
                          id               UUID           NOT NULL,
                          nome             VARCHAR(150)   NOT NULL,
                          descricao        VARCHAR(500),
                          preco            DECIMAL(10,2)  NOT NULL,
                          categoria        VARCHAR(30)    NOT NULL,
                          disponivel       BOOLEAN        NOT NULL DEFAULT TRUE,
                          sazonal          BOOLEAN        NOT NULL DEFAULT FALSE,
                          vigencia_inicio  DATE,
                          vigencia_fim     DATE,
                          CONSTRAINT pk_produtos       PRIMARY KEY (id),
                          CONSTRAINT ck_produtos_preco CHECK (preco >= 0)
);

CREATE TABLE estoque (
                         id            UUID      NOT NULL,
                         unidade_id    UUID      NOT NULL,
                         produto_id    UUID      NOT NULL,
                         quantidade    INT       NOT NULL DEFAULT 0,
                         atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT pk_estoque         PRIMARY KEY (id),
                         CONSTRAINT fk_estoque_unidade FOREIGN KEY (unidade_id) REFERENCES unidades(id),
                         CONSTRAINT fk_estoque_produto FOREIGN KEY (produto_id) REFERENCES produtos(id),
                         CONSTRAINT uq_estoque_un_pr   UNIQUE (unidade_id, produto_id),
                         CONSTRAINT ck_estoque_qtd     CHECK (quantidade >= 0)
);

CREATE TABLE movimentacao_estoque (
                                      id          UUID         NOT NULL,
                                      estoque_id  UUID         NOT NULL,
                                      tipo        VARCHAR(10)  NOT NULL,
                                      quantidade  INT          NOT NULL,
                                      motivo      VARCHAR(255),
                                      criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      CONSTRAINT pk_movimentacao_estoque PRIMARY KEY (id),
                                      CONSTRAINT fk_movest_estoque       FOREIGN KEY (estoque_id) REFERENCES estoque(id),
                                      CONSTRAINT ck_movest_tipo          CHECK (tipo IN ('ENTRADA','SAIDA')),
                                      CONSTRAINT ck_movest_qtd           CHECK (quantidade > 0)
);

CREATE TABLE pedidos (
                         id               UUID          NOT NULL,
                         cliente_id       UUID,
                         unidade_id       UUID          NOT NULL,
                         canal_pedido     VARCHAR(10)   NOT NULL,
                         status           VARCHAR(30)   NOT NULL DEFAULT 'AGUARDANDO_PAGAMENTO',
                         total            DECIMAL(10,2) NOT NULL,
                         forma_pagamento  VARCHAR(20)   NOT NULL,
                         criado_em        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         atualizado_em    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT pk_pedidos         PRIMARY KEY (id),
                         CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios(id),
                         CONSTRAINT fk_pedidos_unidade FOREIGN KEY (unidade_id) REFERENCES unidades(id),
                         CONSTRAINT ck_pedidos_canal   CHECK (canal_pedido IN ('APP','TOTEM','BALCAO','PICKUP','WEB')),
                         CONSTRAINT ck_pedidos_status  CHECK (status IN ('AGUARDANDO_PAGAMENTO','PAGO','EM_PREPARO','PRONTO','ENTREGUE','CANCELADO')),
                         CONSTRAINT ck_pedidos_total   CHECK (total >= 0)
);

CREATE TABLE itens_pedido (
                              id              UUID          NOT NULL,
                              pedido_id       UUID          NOT NULL,
                              produto_id      UUID          NOT NULL,
                              quantidade      INT           NOT NULL,
                              preco_unitario  DECIMAL(10,2) NOT NULL,
                              CONSTRAINT pk_itens_pedido  PRIMARY KEY (id),
                              CONSTRAINT fk_itens_pedido  FOREIGN KEY (pedido_id)  REFERENCES pedidos(id),
                              CONSTRAINT fk_itens_produto FOREIGN KEY (produto_id) REFERENCES produtos(id),
                              CONSTRAINT ck_itens_qtd     CHECK (quantidade > 0),
                              CONSTRAINT ck_itens_preco   CHECK (preco_unitario >= 0)
);

CREATE TABLE pagamentos (
                            id                UUID          NOT NULL,
                            pedido_id         UUID          NOT NULL,
                            valor             DECIMAL(10,2) NOT NULL,
                            status            VARCHAR(20)   NOT NULL DEFAULT 'PENDENTE',
                            gateway_response  VARCHAR(1000),
                            transaction_id    VARCHAR(100),
                            processado_em     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT pk_pagamentos        PRIMARY KEY (id),
                            CONSTRAINT uq_pagamentos_pedido UNIQUE (pedido_id),
                            CONSTRAINT fk_pagamentos_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
                            CONSTRAINT ck_pagamentos_status CHECK (status IN ('PENDENTE','APROVADO','RECUSADO'))
);

CREATE TABLE fidelidade (
                            id            UUID      NOT NULL,
                            cliente_id    UUID      NOT NULL,
                            pontos_saldo  INT       NOT NULL DEFAULT 0,
                            atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT pk_fidelidade         PRIMARY KEY (id),
                            CONSTRAINT uq_fidelidade_cliente UNIQUE (cliente_id),
                            CONSTRAINT fk_fidelidade_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios(id),
                            CONSTRAINT ck_fidelidade_pontos  CHECK (pontos_saldo >= 0)
);

CREATE TABLE historico_fidelidade (
                                      id            UUID        NOT NULL,
                                      fidelidade_id UUID        NOT NULL,
                                      pedido_id     UUID,
                                      pontos        INT         NOT NULL,
                                      tipo          VARCHAR(10) NOT NULL,
                                      criado_em     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      CONSTRAINT pk_historico_fid      PRIMARY KEY (id),
                                      CONSTRAINT fk_histfid_fidelidade FOREIGN KEY (fidelidade_id) REFERENCES fidelidade(id),
                                      CONSTRAINT fk_histfid_pedido     FOREIGN KEY (pedido_id)     REFERENCES pedidos(id),
                                      CONSTRAINT ck_histfid_tipo       CHECK (tipo IN ('ACUMULO','RESGATE'))
);

CREATE TABLE audit_log (
                           id          UUID         NOT NULL,
                           usuario_id  UUID,
                           acao        VARCHAR(100) NOT NULL,
                           entidade    VARCHAR(100) NOT NULL,
                           entidade_id UUID,
                           payload     VARCHAR(2000),
                           criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT pk_audit_log PRIMARY KEY (id)
);

-- Índices para performance
CREATE INDEX idx_pedidos_canal   ON pedidos(canal_pedido);
CREATE INDEX idx_pedidos_status  ON pedidos(status);
CREATE INDEX idx_pedidos_criado  ON pedidos(criado_em);
CREATE INDEX idx_estoque_unidade ON estoque(unidade_id);
CREATE INDEX idx_audit_entidade  ON audit_log(entidade, entidade_id);