-- The salary expectation is optional: the three columns are all null or all set.
-- Existing rows stay null, so this migration does not break a database that already has data.
ALTER TABLE application
    ADD COLUMN salary_amount   BIGINT,
    ADD COLUMN salary_currency TEXT,
    ADD COLUMN salary_basis    TEXT,
    ADD CONSTRAINT application_salary_expectation_complete CHECK (
        (salary_amount IS NULL AND salary_currency IS NULL AND salary_basis IS NULL)
        OR (salary_amount IS NOT NULL AND salary_currency IS NOT NULL AND salary_basis IS NOT NULL));
