-- The closing reason is set if and only if the application is closed.
-- No existing row is closed (there was no way to close one), so they all stay null and meet the check.
ALTER TABLE application
    ADD COLUMN closing_reason TEXT,
    ADD CONSTRAINT application_closing_reason_when_closed CHECK (
        (status = 'CLOSED') = (closing_reason IS NOT NULL));
