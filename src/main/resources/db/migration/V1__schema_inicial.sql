CREATE TABLE usuarios (
    id        BIGSERIAL PRIMARY KEY,
    nome      VARCHAR(150) NOT NULL,
    email     VARCHAR(150) NOT NULL UNIQUE,
    senha     VARCHAR(100) NOT NULL,
    telefone  VARCHAR(30),
    ativo     BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE usuario_perfis (
    usuario_id BIGINT NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    perfis     VARCHAR(30) NOT NULL,
    PRIMARY KEY (usuario_id, perfis)
);

CREATE TABLE clientes (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(150) NOT NULL,
    telefone    VARCHAR(30),
    email       VARCHAR(150),
    usuario_id  BIGINT UNIQUE REFERENCES usuarios (id),
    observacoes TEXT,
    ativo       BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE profissionais (
    id                 BIGSERIAL PRIMARY KEY,
    nome               VARCHAR(150) NOT NULL,
    especialidade      VARCHAR(100),
    usuario_id         BIGINT UNIQUE REFERENCES usuarios (id),
    comissao_padrao    NUMERIC(5,2) NOT NULL DEFAULT 0,
    google_calendar_id VARCHAR(200),
    ativo              BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE servicos (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(150) NOT NULL,
    categoria        VARCHAR(80),
    duracao_minutos  INTEGER NOT NULL,
    preco            NUMERIC(10,2) NOT NULL,
    ativo            BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE produtos (
    id                 BIGSERIAL PRIMARY KEY,
    nome               VARCHAR(150) NOT NULL,
    tipo               VARCHAR(80),
    quantidade_estoque NUMERIC(12,3) NOT NULL DEFAULT 0,
    unidade            VARCHAR(20),
    custo_unitario     NUMERIC(10,2),
    estoque_minimo     NUMERIC(12,3)
);

CREATE TABLE servico_insumos (
    id         BIGSERIAL PRIMARY KEY,
    servico_id BIGINT NOT NULL REFERENCES servicos (id) ON DELETE CASCADE,
    produto_id BIGINT NOT NULL REFERENCES produtos (id),
    quantidade NUMERIC(12,3) NOT NULL
);

CREATE TABLE agendamentos (
    id                 BIGSERIAL PRIMARY KEY,
    cliente_id         BIGINT NOT NULL REFERENCES clientes (id),
    profissional_id    BIGINT NOT NULL REFERENCES profissionais (id),
    servico_id         BIGINT NOT NULL REFERENCES servicos (id),
    data_hora_inicio   TIMESTAMP NOT NULL,
    data_hora_fim      TIMESTAMP NOT NULL,
    status             VARCHAR(20) NOT NULL,
    google_event_id    VARCHAR(200),
    encaixe            BOOLEAN NOT NULL DEFAULT FALSE,
    valor_cobrado      NUMERIC(10,2),
    comissao_valor     NUMERIC(10,2),
    observacoes        TEXT,
    lembrete_enviado   BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_agendamentos_inicio ON agendamentos (data_hora_inicio);
CREATE INDEX idx_agendamentos_prof ON agendamentos (profissional_id, data_hora_inicio);

CREATE TABLE fichas_tecnicas (
    id                 BIGSERIAL PRIMARY KEY,
    cliente_id         BIGINT NOT NULL UNIQUE REFERENCES clientes (id),
    tipo               VARCHAR(80),
    historico_quimicas TEXT,
    porosidade         VARCHAR(80),
    alergias           VARCHAR(255),
    observacoes        TEXT
);

CREATE TABLE fotos_ficha (
    id        BIGSERIAL PRIMARY KEY,
    ficha_id  BIGINT NOT NULL REFERENCES fichas_tecnicas (id) ON DELETE CASCADE,
    tipo      VARCHAR(10) NOT NULL,
    arquivo   VARCHAR(255) NOT NULL,
    legenda   VARCHAR(255),
    data_hora TIMESTAMP NOT NULL
);

CREATE TABLE lancamentos (
    id              BIGSERIAL PRIMARY KEY,
    tipo            VARCHAR(10) NOT NULL,
    categoria       VARCHAR(80),
    descricao       VARCHAR(255) NOT NULL,
    valor           NUMERIC(12,2) NOT NULL,
    data_lancamento DATE NOT NULL,
    agendamento_id  BIGINT REFERENCES agendamentos (id)
);
CREATE INDEX idx_lancamentos_data ON lancamentos (data_lancamento);
