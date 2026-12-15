-- Os chamados já existentes foram classificados por quem os abriu.
ALTER TABLE chamado ADD COLUMN origem_classificacao VARCHAR(30) NOT NULL DEFAULT 'INFORMADA';
-- O padrão só serve para preencher o passado; daqui em diante a aplicação informa a origem sempre.
ALTER TABLE chamado ALTER COLUMN origem_classificacao DROP DEFAULT;

ALTER TABLE chamado ADD COLUMN resumo VARCHAR(2000);
ALTER TABLE chamado ADD COLUMN resumido_em TIMESTAMP WITH TIME ZONE;
