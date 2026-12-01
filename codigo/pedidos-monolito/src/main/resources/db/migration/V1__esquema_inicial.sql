-- Catálogo
CREATE TABLE produto (
    id       UUID           PRIMARY KEY,
    sku      VARCHAR(30)    NOT NULL UNIQUE,
    nome     VARCHAR(120)   NOT NULL,
    unidade  VARCHAR(10)    NOT NULL,
    preco    NUMERIC(10, 2) NOT NULL CHECK (preco > 0),
    ativo    BOOLEAN        NOT NULL,
    versao   BIGINT         NOT NULL
);

-- Estoque
CREATE TABLE item_estoque (
    sku         VARCHAR(30) PRIMARY KEY,
    disponivel  INTEGER     NOT NULL CHECK (disponivel >= 0),
    reservado   INTEGER     NOT NULL CHECK (reservado >= 0),
    versao      BIGINT      NOT NULL
);

-- Pedidos
CREATE TABLE pedido (
    id                UUID           PRIMARY KEY,
    cnpj_cliente      VARCHAR(14)    NOT NULL CHECK (cnpj_cliente ~ '^[0-9]{14}$'),
    logradouro        VARCHAR(160)   NOT NULL,
    bairro            VARCHAR(80)    NOT NULL,
    latitude          DOUBLE PRECISION NOT NULL,
    longitude         DOUBLE PRECISION NOT NULL,
    status            VARCHAR(20)    NOT NULL,
    valor_total       NUMERIC(12, 2) NOT NULL,
    criado_em         TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    ordem_entrega     INTEGER,
    previsao_entrega  TIMESTAMP(6) WITH TIME ZONE,
    versao            BIGINT         NOT NULL
);
CREATE INDEX ix_pedido_status ON pedido (status);
CREATE INDEX ix_pedido_cliente ON pedido (cnpj_cliente, criado_em DESC);

CREATE TABLE item_pedido (
    pedido_id       UUID           NOT NULL REFERENCES pedido (id),
    sku             VARCHAR(30)    NOT NULL,
    quantidade      INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(10, 2) NOT NULL
);
CREATE INDEX ix_item_pedido_pedido ON item_pedido (pedido_id);

-- Expedição
CREATE TABLE entrega (
    pedido_id         UUID             PRIMARY KEY,
    roteiro_id        UUID             NOT NULL,
    ordem             INTEGER          NOT NULL,
    distancia_km      DOUBLE PRECISION NOT NULL,
    previsao_chegada  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    status            VARCHAR(20)      NOT NULL,
    concluida_em      TIMESTAMP(6) WITH TIME ZONE,
    versao            BIGINT           NOT NULL
);
CREATE INDEX ix_entrega_roteiro ON entrega (roteiro_id, ordem);

-- Registro de publicação de eventos do Spring Modulith (padrão Transactional Outbox)
CREATE TABLE event_publication (
    id                      UUID          PRIMARY KEY,
    listener_id             VARCHAR(512)  NOT NULL,
    event_type              VARCHAR(512)  NOT NULL,
    serialized_event        TEXT          NOT NULL,
    publication_date        TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    completion_date         TIMESTAMP(6) WITH TIME ZONE,
    last_resubmission_date  TIMESTAMP(6) WITH TIME ZONE,
    completion_attempts     INTEGER       NOT NULL DEFAULT 0,
    status                  VARCHAR(16)
);
CREATE INDEX ix_event_publication_incompletas ON event_publication (completion_date)
    WHERE completion_date IS NULL;
