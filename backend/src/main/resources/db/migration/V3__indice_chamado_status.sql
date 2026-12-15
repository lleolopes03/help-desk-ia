-- Atende a listagem paginada com filtro por status, ordenada pelos mais recentes.
CREATE INDEX idx_chamado_status_criado_em ON chamado (status, criado_em DESC);
