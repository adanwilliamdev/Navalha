CREATE TABLE expedientes (
    id BIGSERIAL PRIMARY KEY,
    profissional_id BIGINT NOT NULL REFERENCES profissionais(id) ON DELETE CASCADE,
    dia_semana INTEGER NOT NULL CHECK (dia_semana BETWEEN 1 AND 7),
    inicio TIME NOT NULL,
    fim TIME NOT NULL,
    pausa_inicio TIME,
    pausa_fim TIME,
    UNIQUE (profissional_id, dia_semana)
);
CREATE TABLE folgas (
    id BIGSERIAL PRIMARY KEY,
    profissional_id BIGINT REFERENCES profissionais(id) ON DELETE CASCADE,
    data DATE NOT NULL,
    motivo VARCHAR(120)
);
