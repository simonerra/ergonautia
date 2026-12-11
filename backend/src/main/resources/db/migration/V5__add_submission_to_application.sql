-- The submission is optional: both columns are null (not submitted yet) or both are set.
-- Existing rows stay null, so this migration does not break a database that already has data.
ALTER TABLE application
    ADD COLUMN submitted_on        DATE,
    ADD COLUMN submission_channel  TEXT,
    ADD CONSTRAINT application_submission_complete CHECK (
        (submitted_on IS NULL AND submission_channel IS NULL)
        OR (submitted_on IS NOT NULL AND submission_channel IS NOT NULL));
