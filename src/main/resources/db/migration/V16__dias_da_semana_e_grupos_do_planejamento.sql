-- Dias da semana dos gastos recorrentes semanais e grupos da tela de Planejamento.
--
-- Sem dias da semana, o recorrente semanal continua no dia da semana do início.
-- Os dados que já existem ficam sem grupo.

ALTER TABLE gastos_recorrentes ADD COLUMN dias_semana VARCHAR(60);
ALTER TABLE gastos_recorrentes ADD COLUMN grupo_planejamento VARCHAR(255);
ALTER TABLE gastos_recorrentes ADD CONSTRAINT ck_gastos_recorrentes_dias_semana
    CHECK (dias_semana IS NULL OR frequencia = 'SEMANAL');

ALTER TABLE gastos ADD COLUMN grupo_planejamento VARCHAR(255);
