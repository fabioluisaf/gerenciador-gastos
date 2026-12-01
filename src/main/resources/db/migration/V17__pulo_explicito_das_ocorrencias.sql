-- Uma data só é pulada quando o usuário pede.
--
-- Antes, toda ocorrência sem gasto contava como pulada. Agora, apagar o gasto
-- deixa a data pendente de novo, e ela não é lançada automaticamente outra vez.
-- As ocorrências sem gasto que já existem continuam puladas.

ALTER TABLE ocorrencias_recorrentes ADD COLUMN pulada BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE ocorrencias_recorrentes SET pulada = TRUE WHERE gasto_id IS NULL;

ALTER TABLE ocorrencias_recorrentes ADD CONSTRAINT ck_ocorrencias_recorrentes_pulada_sem_gasto
    CHECK (NOT pulada OR gasto_id IS NULL);
