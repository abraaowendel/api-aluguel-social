-- Executar uma única vez antes de iniciar a nova versão, após backup.
-- Classifique manualmente os bairros antigos que não correspondam às opções.
BEGIN;
LOCK TABLE tb_beneficiarios IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM tb_beneficiarios
        WHERE logradouro IS NULL OR trim(logradouro) = ''
    ) THEN
        RAISE EXCEPTION 'Existem logradouros vazios. Preencha os registros antes da migração.';
    END IF;
    IF EXISTS (
        SELECT 1 FROM tb_beneficiarios
        WHERE bairro IS NULL OR upper(trim(bairro)) NOT IN ('CENTRO', 'ZONA RURAL', 'ZONA_RURAL')
    ) THEN
        RAISE EXCEPTION 'Existem bairros não classificados. Revise os registros antes da migração.';
    END IF;
END $$;

UPDATE tb_beneficiarios
SET bairro = CASE WHEN upper(trim(bairro)) = 'CENTRO' THEN 'CENTRO' ELSE 'ZONA_RURAL' END;

ALTER TABLE tb_beneficiarios ALTER COLUMN bairro SET NOT NULL;
ALTER TABLE tb_beneficiarios ALTER COLUMN logradouro SET NOT NULL;
ALTER TABLE tb_beneficiarios ADD CONSTRAINT ck_beneficiario_bairro CHECK (bairro IN ('CENTRO', 'ZONA_RURAL'));
COMMIT;
