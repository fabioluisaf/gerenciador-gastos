-- Gastos que se repetem e as datas deles que já foram resolvidas.
--
-- Cada ocorrência guarda uma data lançada (com gasto) ou pulada (sem gasto).
-- Apagar o gasto deixa a ocorrência sem gasto, então a data conta como pulada
-- e não é lançada de novo.

CREATE TABLE gastos_recorrentes (
    id UUID PRIMARY KEY,
    dono_id UUID NOT NULL,
    nome VARCHAR(255) NOT NULL,
    valor NUMERIC(19, 2) NOT NULL,
    valor_estimado BOOLEAN NOT NULL,
    categoria VARCHAR(255) NOT NULL,
    metodo_pagamento_id UUID NOT NULL,
    descricao TEXT,
    frequencia VARCHAR(20) NOT NULL,
    intervalo INTEGER NOT NULL,
    inicio DATE NOT NULL,
    fim DATE,
    acompanhar_desde DATE NOT NULL,
    automatico_desde DATE,
    CONSTRAINT fk_gastos_recorrentes_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id),
    CONSTRAINT fk_gastos_recorrentes_metodo FOREIGN KEY (metodo_pagamento_id) REFERENCES metodos_pagamento (id),
    CONSTRAINT ck_gastos_recorrentes_frequencia CHECK (frequencia IN ('SEMANAL', 'MENSAL', 'ANUAL')),
    CONSTRAINT ck_gastos_recorrentes_intervalo CHECK (intervalo > 0),
    CONSTRAINT ck_gastos_recorrentes_fim CHECK (fim IS NULL OR fim >= inicio),
    CONSTRAINT ck_gastos_recorrentes_estimado_manual CHECK (NOT valor_estimado OR automatico_desde IS NULL)
);

CREATE INDEX idx_gastos_recorrentes_dono_id ON gastos_recorrentes (dono_id);
CREATE INDEX idx_gastos_recorrentes_metodo_pagamento_id ON gastos_recorrentes (metodo_pagamento_id);

CREATE TABLE ocorrencias_recorrentes (
    id UUID PRIMARY KEY,
    dono_id UUID NOT NULL,
    gasto_recorrente_id UUID NOT NULL,
    data DATE NOT NULL,
    gasto_id UUID,
    CONSTRAINT fk_ocorrencias_recorrentes_dono FOREIGN KEY (dono_id) REFERENCES usuarios (id),
    CONSTRAINT fk_ocorrencias_recorrentes_recorrente
        FOREIGN KEY (gasto_recorrente_id) REFERENCES gastos_recorrentes (id) ON DELETE CASCADE,
    CONSTRAINT fk_ocorrencias_recorrentes_gasto FOREIGN KEY (gasto_id) REFERENCES gastos (id) ON DELETE SET NULL,
    CONSTRAINT uq_ocorrencias_recorrentes_data UNIQUE (gasto_recorrente_id, data),
    CONSTRAINT uq_ocorrencias_recorrentes_gasto UNIQUE (gasto_id)
);

CREATE INDEX idx_ocorrencias_recorrentes_dono_id ON ocorrencias_recorrentes (dono_id);

ALTER TABLE gastos ADD COLUMN lancado_automaticamente BOOLEAN NOT NULL DEFAULT FALSE;
