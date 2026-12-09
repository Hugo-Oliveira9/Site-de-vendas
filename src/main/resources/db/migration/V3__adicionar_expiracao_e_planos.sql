ALTER TABLE usuarios ADD COLUMN plano VARCHAR(20) NOT NULL DEFAULT 'GRATUITO';
ALTER TABLE usuarios ADD COLUMN plano_premium_ate TIMESTAMP(6);

ALTER TABLE anuncios ADD COLUMN plano_anuncio VARCHAR(20) NOT NULL DEFAULT 'BASICO';
ALTER TABLE anuncios ADD COLUMN duracao_dias INTEGER NOT NULL DEFAULT 15;
ALTER TABLE anuncios ADD COLUMN expira_em TIMESTAMP(6);
ALTER TABLE anuncios ADD COLUMN exclusao_prevista_em TIMESTAMP(6);
ALTER TABLE anuncios ADD COLUMN aviso_expiracao_enviado_em TIMESTAMP(6);

CREATE INDEX idx_anuncios_expira_em ON anuncios (expira_em);
CREATE INDEX idx_anuncios_exclusao_prevista_em ON anuncios (exclusao_prevista_em);
