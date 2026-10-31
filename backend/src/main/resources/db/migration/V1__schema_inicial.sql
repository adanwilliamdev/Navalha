CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    telefone VARCHAR(30)
);

CREATE TABLE usuario_perfis (
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    perfil VARCHAR(30) NOT NULL,
    PRIMARY KEY (usuario_id, perfil)
);

CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    telefone VARCHAR(30),
    email VARCHAR(160),
    usuario_id BIGINT REFERENCES usuarios(id),
    observacoes TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE profissionais (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    especialidade VARCHAR(120),
    usuario_id BIGINT REFERENCES usuarios(id),
    comissao_padrao NUMERIC(5,2) NOT NULL DEFAULT 0,
    google_calendar_id VARCHAR(200),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE produtos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    tipo VARCHAR(60),
    quantidade_estoque NUMERIC(12,3) NOT NULL DEFAULT 0,
    unidade VARCHAR(20),
    custo_unitario NUMERIC(10,2) NOT NULL DEFAULT 0,
    estoque_minimo NUMERIC(12,3) NOT NULL DEFAULT 0
);

CREATE TABLE servicos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    categoria VARCHAR(60),
    duracao_minutos INTEGER NOT NULL,
    preco NUMERIC(10,2) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE servico_insumos (
    id BIGSERIAL PRIMARY KEY,
    servico_id BIGINT REFERENCES servicos(id) ON DELETE CASCADE,
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    quantidade NUMERIC(12,3) NOT NULL
);

CREATE TABLE fichas_tecnicas (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    tipo VARCHAR(60),
    historico_quimicas TEXT,
    porosidade VARCHAR(60),
    alergias VARCHAR(255),
    observacoes TEXT
);

CREATE TABLE agendamentos (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id),
    profissional_id BIGINT NOT NULL REFERENCES profissionais(id),
    servico_id BIGINT NOT NULL REFERENCES servicos(id),
    data_hora_inicio TIMESTAMP NOT NULL,
    data_hora_fim TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    encaixe BOOLEAN NOT NULL DEFAULT FALSE,
    lembrete_enviado BOOLEAN NOT NULL DEFAULT FALSE,
    google_event_id VARCHAR(200)
);
CREATE INDEX idx_agendamentos_inicio ON agendamentos(data_hora_inicio);
CREATE INDEX idx_agendamentos_prof ON agendamentos(profissional_id, data_hora_inicio);

CREATE TABLE lancamentos (
    id BIGSERIAL PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    descricao VARCHAR(200) NOT NULL,
    valor NUMERIC(12,2) NOT NULL,
    data DATE NOT NULL,
    agendamento_id BIGINT REFERENCES agendamentos(id) ON DELETE SET NULL,
    profissional_id BIGINT REFERENCES profissionais(id)
);
CREATE INDEX idx_lancamentos_data ON lancamentos(data);
