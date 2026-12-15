-- Todo chamado tem um dono. NOT NULL falha se já houver chamados sem dono; em desenvolvimento,
-- recrie o banco local (docker compose down -v).
ALTER TABLE chamado ADD COLUMN solicitante_id BIGINT NOT NULL REFERENCES usuario (id);

CREATE INDEX idx_chamado_solicitante_criado_em ON chamado (solicitante_id, criado_em DESC);
