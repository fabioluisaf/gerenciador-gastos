-- Usuários identificados por um provedor externo (hoje o Tailscale) e
-- compartilhamento de contas entre eles.
--
-- Cada registro passa a pertencer a um usuário (dono_id). Os dados que já
-- existiam ficam com o usuário "legado", que é vinculado ao primeiro login
-- cujo sujeito for igual a api.identidade.dono-dados-legados.

CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    provedor VARCHAR(50) NOT NULL,
    sujeito VARCHAR(255) NOT NULL,
    nome VARCHAR(255) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuarios_provedor_sujeito UNIQUE (provedor, sujeito)
);

INSERT INTO usuarios (id, provedor, sujeito, nome)
VALUES ('d173ac6c-a54a-421b-bf36-adacecfd405c', 'legado', 'dados-anteriores', 'Dados anteriores');

CREATE TABLE compartilhamentos (
    dono_id UUID NOT NULL,
    convidado_id UUID NOT NULL,
    permissao VARCHAR(20) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_compartilhamentos PRIMARY KEY (dono_id, convidado_id),
    CONSTRAINT fk_compartilhamentos_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_compartilhamentos_convidado FOREIGN KEY (convidado_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT ck_compartilhamentos_permissao CHECK (permissao IN ('LEITURA', 'EDICAO')),
    CONSTRAINT ck_compartilhamentos_outro_usuario CHECK (dono_id <> convidado_id)
);

CREATE INDEX idx_compartilhamentos_convidado_id ON compartilhamentos (convidado_id);

ALTER TABLE instituicoes_financeiras ADD COLUMN dono_id UUID;
ALTER TABLE metodos_pagamento ADD COLUMN dono_id UUID;
ALTER TABLE faturas ADD COLUMN dono_id UUID;
ALTER TABLE compras_parceladas ADD COLUMN dono_id UUID;
ALTER TABLE gastos ADD COLUMN dono_id UUID;
ALTER TABLE grupos_planejados ADD COLUMN dono_id UUID;

UPDATE instituicoes_financeiras SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';
UPDATE metodos_pagamento SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';
UPDATE faturas SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';
UPDATE compras_parceladas SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';
UPDATE gastos SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';
UPDATE grupos_planejados SET dono_id = 'd173ac6c-a54a-421b-bf36-adacecfd405c';

ALTER TABLE instituicoes_financeiras ALTER COLUMN dono_id SET NOT NULL;
ALTER TABLE metodos_pagamento ALTER COLUMN dono_id SET NOT NULL;
ALTER TABLE faturas ALTER COLUMN dono_id SET NOT NULL;
ALTER TABLE compras_parceladas ALTER COLUMN dono_id SET NOT NULL;
ALTER TABLE gastos ALTER COLUMN dono_id SET NOT NULL;
ALTER TABLE grupos_planejados ALTER COLUMN dono_id SET NOT NULL;

ALTER TABLE instituicoes_financeiras
    ADD CONSTRAINT fk_instituicoes_financeiras_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);
ALTER TABLE metodos_pagamento
    ADD CONSTRAINT fk_metodos_pagamento_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);
ALTER TABLE faturas
    ADD CONSTRAINT fk_faturas_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);
ALTER TABLE compras_parceladas
    ADD CONSTRAINT fk_compras_parceladas_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);
ALTER TABLE gastos
    ADD CONSTRAINT fk_gastos_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);
ALTER TABLE grupos_planejados
    ADD CONSTRAINT fk_grupos_planejados_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id);

CREATE INDEX idx_instituicoes_financeiras_dono_id ON instituicoes_financeiras (dono_id);
CREATE INDEX idx_metodos_pagamento_dono_id ON metodos_pagamento (dono_id);
CREATE INDEX idx_faturas_dono_id ON faturas (dono_id);
CREATE INDEX idx_compras_parceladas_dono_id ON compras_parceladas (dono_id);
CREATE INDEX idx_gastos_dono_id ON gastos (dono_id);
CREATE INDEX idx_grupos_planejados_dono_id ON grupos_planejados (dono_id);

-- O nome da instituição passa a ser único por usuário
DROP INDEX uq_instituicoes_financeiras_nome;
CREATE UNIQUE INDEX uq_instituicoes_financeiras_dono_nome ON instituicoes_financeiras (dono_id, LOWER(nome));
