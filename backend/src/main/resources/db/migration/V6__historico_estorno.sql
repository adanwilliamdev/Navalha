CREATE TABLE estornos (
    id BIGSERIAL PRIMARY KEY,
    agendamento_id BIGINT NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    descricao VARCHAR(200) NOT NULL,
    valor NUMERIC(12,2) NOT NULL,
    data_lancamento DATE NOT NULL,
    usuario VARCHAR(160) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT now()
);
