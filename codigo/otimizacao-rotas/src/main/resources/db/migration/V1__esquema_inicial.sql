CREATE TABLE roteiro (
    id                  UUID             PRIMARY KEY,
    data_entrega        DATE             NOT NULL,
    quantidade_paradas  INTEGER          NOT NULL,
    distancia_total_km  DOUBLE PRECISION NOT NULL,
    criado_em           TIMESTAMP(6) WITH TIME ZONE NOT NULL
);

CREATE TABLE parada (
    pedido_id     UUID             PRIMARY KEY,
    data_entrega  DATE             NOT NULL,
    bairro        VARCHAR(80)      NOT NULL,
    latitude      DOUBLE PRECISION NOT NULL,
    longitude     DOUBLE PRECISION NOT NULL,
    volumes       INTEGER          NOT NULL,
    recebida_em   TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    roteiro_id    UUID             REFERENCES roteiro (id),
    ordem         INTEGER
);
CREATE INDEX ix_parada_pendente ON parada (data_entrega) WHERE roteiro_id IS NULL;
