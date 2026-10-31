-- Gerenciamento de usuários pela interface: usuários podem ser desativados sem perder histórico.
ALTER TABLE usuarios ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;

-- Um usuário só pode estar vinculado a uma profissional e a uma cliente.
CREATE UNIQUE INDEX uq_profissionais_usuario ON profissionais(usuario_id) WHERE usuario_id IS NOT NULL;
CREATE UNIQUE INDEX uq_clientes_usuario ON clientes(usuario_id) WHERE usuario_id IS NOT NULL;

-- Conexão OAuth2 de cada profissional com a própria conta Google.
-- refresh_token fica cifrado (AES-GCM) pela aplicação; nunca é exposto pela API.
CREATE TABLE google_conexoes (
    id BIGSERIAL PRIMARY KEY,
    profissional_id BIGINT NOT NULL UNIQUE REFERENCES profissionais(id) ON DELETE CASCADE,
    email VARCHAR(160),
    refresh_token VARCHAR(1000) NOT NULL,
    reautorizar BOOLEAN NOT NULL DEFAULT FALSE,
    conectado_em TIMESTAMP NOT NULL
);
