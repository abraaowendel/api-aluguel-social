-- Executar uma única vez no PostgreSQL após conferir o esquema e fazer backup.
-- A transação é cancelada se houver recibos do mesmo beneficiário no mesmo mês.
BEGIN;

LOCK TABLE tb_recibos IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM tb_recibos
        GROUP BY beneficiario_id, date_trunc('month', referencia)
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Existem recibos duplicados por beneficiário e mês. Resolva-os antes da migração.';
    END IF;
END $$;

UPDATE tb_recibos
SET referencia = date_trunc('month', referencia)::date
WHERE referencia <> date_trunc('month', referencia)::date;

ALTER TABLE tb_recibos
    ADD CONSTRAINT ck_recibo_referencia_inicio_mes
    CHECK (referencia = date_trunc('month', referencia)::date);

COMMIT;
